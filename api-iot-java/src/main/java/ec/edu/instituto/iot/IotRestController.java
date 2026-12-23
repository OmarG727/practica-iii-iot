package ec.edu.instituto.iot;

import java.io.OutputStream;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fazecast.jSerialComm.SerialPort;

import jakarta.annotation.PostConstruct;
//import java.util.Scanner;

@RestController
@RequestMapping("/api/iot")
@CrossOrigin(origins = "*")
public class IotRestController {

    private SerialPort puertoSerial;
    private volatile double temperaturaActual = 0.0;
    private volatile boolean ventiladorEncendido = false;

    @PostConstruct
    public void conectarArduino() {
        puertoSerial = SerialPort.getCommPort("COM11");
        puertoSerial.setBaudRate(9600);
        puertoSerial.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 2000, 0);
        if (puertoSerial.openPort()) {
            System.out.println(">>> Puerto Serial COM11 conectado con SimulIDE <<<");
            new Thread(() -> {
                byte[] buffer = new byte[128];
                StringBuilder linea = new StringBuilder();
                while (puertoSerial.isOpen()) {
                    int leidos = puertoSerial.readBytes(buffer, buffer.length);
                    if (leidos > 0) {
                        String chunk = new String(buffer, 0, leidos);
                        System.out.println("CHUNK: [" + chunk + "]");
                        linea.append(chunk);
                        int idx;
                        while ((idx = linea.indexOf("\n")) >= 0) {
                            String dato = linea.substring(0, idx).trim();
                            linea.delete(0, idx + 1);
                            System.out.println("RX COM11: [" + dato + "]");
                            try {
                                this.temperaturaActual = Double.parseDouble(dato);
                            } catch (NumberFormatException ex) {
                                System.out.println("No numérico: " + dato);
                            }
                        }
                    }
                }
            }).start();
        } else {
            System.out.println(">>> ERROR: No se pudo abrir COM11 <<<");
        }
    }

    @GetMapping("/estado")
    public Map<String, Object> obtenerEstado() {
        return Map.of(
                "temperatura", temperaturaActual,
                "ventilador", ventiladorEncendido
        );
    }

    @PostMapping("/ventilador")
    public Map<String, Object> cambiarVentilador(@RequestBody Map<String, Boolean> payload) {
        boolean encender = payload.getOrDefault("encendido", false);
        try {
            if (puertoSerial != null && puertoSerial.isOpen()) {
                OutputStream salida = puertoSerial.getOutputStream();
                salida.write(encender ? '1' : '0');
                salida.flush();
                this.ventiladorEncendido = encender;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Map.of("ventilador", ventiladorEncendido);
    }
}
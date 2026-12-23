package ec.edu.instituto.iot_backend;

import com.fazecast.jSerialComm.SerialPort;
import jakarta.annotation.PostConstruct;
import org.springframework.web.bind.annotation.*;

import java.io.OutputStream;
import java.util.Map;
import java.util.Scanner;

@RestController
@RequestMapping("/api/iot")
@CrossOrigin(origins = "*")
public class IotRestController {

    private SerialPort puertoSerial;
    private double temperaturaActual = 0.0;
    private boolean ventiladorEncendido = false;

    @PostConstruct
    public void conectarArduino() {
        puertoSerial = SerialPort.getCommPort("COM11");
        puertoSerial.setBaudRate(9600);

        if (puertoSerial.openPort()) {
    System.out.println(">>> Puerto Serial COM11 conectado con SimulIDE <<<");

        new Thread(() -> {
            try (Scanner lector = new Scanner(puertoSerial.getInputStream())) {
                while (lector.hasNextLine()) {
                    String dato = lector.nextLine().trim();

                    System.out.println("Dato recibido desde Arduino: " + dato);

                    try {
                        this.temperaturaActual = Double.parseDouble(dato);
                    } catch (NumberFormatException ignored) {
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
        return Map.of("temperatura", temperaturaActual, "ventilador", ventiladorEncendido);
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
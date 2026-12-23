import React, { useState, useEffect } from 'react';
import { StyleSheet, Text, View, TouchableOpacity } from 'react-native';

const API_URL = 'http://192.168.100.48:8080/api/iot';

export default function App() {
  const [temperatura, setTemperatura] = useState(0);
  const [ventilador, setVentilador] = useState(false);

  // Consultar temperatura cada 1.5 segundos
  useEffect(() => {
    const timer = setInterval(async () => {
      try {
        const res = await fetch(`${API_URL}/estado`);
        const data = await res.json();
        setTemperatura(data.temperatura);
        setVentilador(data.ventilador);
      } catch (e) {
        console.log('Esperando conexión con Spring Boot...');
      }
    }, 1500);
    return () => clearInterval(timer);
  }, []);

  // Enviar comando al hardware
  const alternarVentilador = async () => {
    const nuevoEstado = !ventilador;
    const res = await fetch(`${API_URL}/ventilador`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ encendido: nuevoEstado }),
    });
    const data = await res.json();
    setVentilador(data.ventilador);
  };

  const alertaCalor = temperatura > 35;

  return (
    <View style={styles.container}>
      <Text style={styles.titulo}>Control Térmico IoT</Text>
      <View style={[styles.tarjeta, alertaCalor && styles.tarjetaAlerta]}>
        <Text style={styles.subtitulo}>Sensor Nodo 01</Text>
        <Text style={styles.grados}>{temperatura.toFixed(1)} °C</Text>
        {alertaCalor && <Text style={styles.textoAlerta}>¡TEMPERATURA CRÍTICA!</Text>}
      </View>
      <TouchableOpacity
        style={[styles.boton, ventilador ? styles.btnOff : styles.btnOn]}
        onPress={alternarVentilador}
      >
        <Text style={styles.btnTexto}>
          {ventilador ? 'Apagar Ventilador (ACTIVO)' : 'Encender Ventilador (APAGADO)'}
        </Text>
      </TouchableOpacity>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#0f172a', justifyContent: 'center', padding: 24 },
  titulo: { fontSize: 26, fontWeight: 'bold', color: '#f8fafc', textAlign: 'center', marginBottom: 24 },
  tarjeta: { backgroundColor: '#1e293b', padding: 32, borderRadius: 16, alignItems: 'center', marginBottom: 28 },
  tarjetaAlerta: { backgroundColor: '#450a0a', borderWidth: 2, borderColor: '#ef4444' },
  subtitulo: { color: '#94a3b8', fontSize: 14, marginBottom: 8 },
  grados: { color: '#38bdf8', fontSize: 52, fontWeight: 'bold' },
  textoAlerta: { color: '#fca5a5', fontWeight: 'bold', marginTop: 10 },
  boton: { padding: 18, borderRadius: 12, alignItems: 'center' },
  btnOn: { backgroundColor: '#16a34a' },
  btnOff: { backgroundColor: '#dc2626' },
  btnTexto: { color: '#ffffff', fontSize: 16, fontWeight: 'bold' },
});
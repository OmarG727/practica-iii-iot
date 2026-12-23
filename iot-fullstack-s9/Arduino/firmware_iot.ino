const int PIN_SENSOR = A0;
const int PIN_VENTILADOR = 13;

void setup() {
  Serial.begin(9600);
  pinMode(PIN_VENTILADOR, OUTPUT);
}

void loop() {
  int valorCrudo = analogRead(PIN_SENSOR);
  float temperatura = (valorCrudo * 50.0) / 1023.0;
  Serial.println(temperatura, 1);

  if (Serial.available() > 0) {
    char orden = Serial.read();
    if (orden == '1') {
      digitalWrite(PIN_VENTILADOR, HIGH);
    } else if (orden == '0') {
      digitalWrite(PIN_VENTILADOR, LOW);
    }
  }

  delay(1000);
}
#include <ESP8266WiFi.h>
#include <ESP8266HTTPClient.h>
#include <WiFiClientSecureBearSSL.h>
#include <ArduinoJson.h>
#include <time.h>
#include <sys/time.h>
#include "secrets.h"

// ==========================================
// 1. PINES DE HARDWARE (ESP8266)
// ==========================================
const uint8_t PIN_SONIDO_DIG = 5;   // D1 (GPIO5)  -> DO del KY-037
const uint8_t PIN_SONIDO_ANA = A0;  // A0 (ADC0)   -> AO del KY-037
const uint8_t PIN_PIR        = 12;  // D6 (GPIO12) -> OUT del PIR
const uint8_t PIN_ZUMBADOR   = 14;  // D5 (GPIO14) -> + / S del Zumbador

// ==========================================
// 2. CLIENTES TLS Y AUTENTICACIÓN FIREBASE
// ==========================================
BearSSL::WiFiClientSecure clientSecure;
BearSSL::X509List certFirebase;

String firebaseIdToken             = "";
unsigned long tUltimoLoginFirebase = 0;
const unsigned long RENOVAR_TOKEN_MS = 50UL * 60UL * 1000UL; // Renueva cada 50 min (expira a los 60 min)

// ==========================================
// 3. PARÁMETROS OPERATIVOS
// ==========================================
const unsigned long TIEMPO_CALIBRACION_MS = 10000; // 10s estabilización PIR + ruido base
const unsigned long DURACION_SIRENA_MS    = 45000; // 45s de sirena activa
const unsigned long INTERVALO_SIRENA_MS   = 200;   // Velocidad alternancia sirena
const unsigned long COOLDOWN_DISPARO_MS   = 4000;  // Tiempo de gracia tras silenciar
const unsigned long INTERVALO_MUESTREO_MS = 80;    // Lectura analógica fluida
const unsigned long INTERVALO_FIREBASE_MS = 1000;  // Sincronización con Firebase cada 1s

enum EstadoSistema {
  CALIBRANDO,
  DESARMADO,
  ARMADO,
  ALARMA
};

EstadoSistema estadoActual = CALIBRANDO;

// Temporizadores
unsigned long tInicioSistema  = 0;
unsigned long tInicioAlarma   = 0;
unsigned long tUltimoTono     = 0;
unsigned long tBloqueoHasta   = 0;
unsigned long tUltimoMuestreo = 0;
unsigned long tUltimoFirebase = 0;
bool forzarSyncFirebase       = true;
bool tonoAgudo                = false;
String causaAlarma            = "Ninguna";

// Variables de interrupción (ISR)
volatile bool isrEventoPIR             = false;
volatile unsigned long isrConteoPIR    = 0;
volatile bool isrEventoSonido          = false;
volatile unsigned long isrConteoSonido = 0;

// Telemetría y salud de sensores
int estadoActualPIR             = LOW;
unsigned long tCambioPIR        = 0;
bool pirSaludOK                 = true;
String mensajeDiagPIR           = "Estable";

int estadoActualSonido          = LOW;
unsigned long tCambioSonido     = 0;
int valorA0Actual               = 0;
int lineaBaseA0                 = 512;
int picoDeltaA0                 = 0;
int umbralDeltaA0               = 45;
unsigned long sumaCalibracionA0 = 0;
unsigned long muestrasCalA0     = 0;
bool sonidoSaludOK              = true;
String mensajeDiagSonido        = "Estable";

// Bitácora circular (últimos 12 eventos)
struct Evento {
  String tiempo;
  String categoria;
  String texto;
};

const int MAX_LOG = 12;
Evento historial[MAX_LOG];
int cantidadLog = 0;

// ==========================================
// 4. RUTINAS DE INTERRUPCIÓN (EN RAM)
// ==========================================
void IRAM_ATTR manejarInterrupcionPIR() {
  if (digitalRead(PIN_PIR) == HIGH) {
    isrEventoPIR = true;
    isrConteoPIR++;
  }
}

void IRAM_ATTR manejarInterrupcionSonido() {
  isrEventoSonido = true;
  isrConteoSonido++;
}

// ==========================================
// 5. FUNCIONES DEL SISTEMA
// ==========================================
String formatoUptime(unsigned long ms) {
  unsigned long seg = ms / 1000;
  char buf[12];
  sprintf(buf, "%02lu:%02lu:%02lu", seg / 3600, (seg % 3600) / 60, seg % 60);
  return String(buf);
}

void agregarLog(const String& cat, const String& txt) {
  for (int i = MAX_LOG - 1; i > 0; i--) {
    historial[i] = historial[i - 1];
  }
  historial[0].tiempo    = formatoUptime(millis());
  historial[0].categoria = cat;
  historial[0].texto     = txt;
  if (cantidadLog < MAX_LOG) cantidadLog++;

  Serial.println("[" + historial[0].tiempo + "] [" + cat + "] " + txt);
}

void bipConfirmacion(int freq, int ms) {
  tone(PIN_ZUMBADOR, freq);
  delay(ms);
  noTone(PIN_ZUMBADOR);
}

void activarAlarma(const String& origen) {
  if (millis() < tBloqueoHasta) return;

  if (estadoActual != ALARMA) {
    estadoActual       = ALARMA;
    tInicioAlarma      = millis();
    causaAlarma        = origen;
    forzarSyncFirebase = true;
    agregarLog("ALARMA", "Intrusión detectada por: " + origen);
  } else if (causaAlarma != origen && causaAlarma != "MOVIMIENTO + SONIDO") {
    causaAlarma        = "MOVIMIENTO + SONIDO";
    forzarSyncFirebase = true;
    agregarLog("ALARMA", "Confirmación doble: MOVIMIENTO + SONIDO");
  }
}

void ejecutarAccion(const String& a, int valor) {
  if (a == "armar") {
    noTone(PIN_ZUMBADOR);
    if (estadoActual == CALIBRANDO && muestrasCalA0 > 0) {
      lineaBaseA0 = sumaCalibracionA0 / muestrasCalA0;
    }
    estadoActual       = ARMADO;
    causaAlarma        = "Ninguna";
    tBloqueoHasta      = millis() + 1000;
    forzarSyncFirebase = true;
    agregarLog("SISTEMA", "Sistema ARMADO");
    bipConfirmacion(1800, 100);
  } 
  else if (a == "desarmar") {
    noTone(PIN_ZUMBADOR);
    estadoActual       = DESARMADO;
    causaAlarma        = "Ninguna";
    forzarSyncFirebase = true;
    agregarLog("SISTEMA", "Sistema DESARMADO (Modo prueba)");
    bipConfirmacion(1200, 100);
  } 
  else if (a == "silenciar") {
    noTone(PIN_ZUMBADOR);
    if (estadoActual == ALARMA) {
      estadoActual       = ARMADO;
      causaAlarma        = "Ninguna";
      tBloqueoHasta      = millis() + COOLDOWN_DISPARO_MS;
      forzarSyncFirebase = true;
      agregarLog("SISTEMA", "Sirena silenciada. Rearmado con 4s de gracia");
    }
  } 
  else if (a == "test") {
    agregarLog("SISTEMA", "Prueba de sirena ejecutada");
    forzarSyncFirebase = true;
    bipConfirmacion(2200, 180);
  }
  else if (a == "umbral") {
    if (valor >= 10 && valor <= 500) {
      umbralDeltaA0      = valor;
      forzarSyncFirebase = true;
      agregarLog("SISTEMA", "Sensibilidad A0 ajustada a +" + String(umbralDeltaA0));
    }
  }
}

// ==========================================
// 6. SINCRONIZACIÓN DE RELOJ, TLS Y AUTH FIREBASE
// ==========================================
time_t utcToEpoch(int y, int m, int d, int hh, int mm, int ss) {
  y -= (m <= 2);
  const int era = (y >= 0 ? y : y - 399) / 400;
  const unsigned yoe = static_cast<unsigned>(y - era * 400);
  const unsigned doy = (153 * (m + (m > 2 ? -3 : 9)) + 2) / 5 + d - 1;
  const unsigned doe = yoe * 365 + yoe / 4 - yoe / 100 + doy;
  long days = era * 146097L + static_cast<long>(doe) - 719468L;
  return (time_t)(days * 86400L + hh * 3600L + mm * 60L + ss);
}

bool sincronizarHoraPorHttp() {
  WiFiClient plainClient;
  HTTPClient httpTime;
  httpTime.setTimeout(4000);
  const char* headerKeys[] = {"Date"};
  httpTime.collectHeaders(headerKeys, 1);

  if (httpTime.begin(plainClient, "http://clients3.google.com/generate_204")) {
    int code = httpTime.GET();
    if (code > 0 && httpTime.hasHeader("Date")) {
      String dateHeader = httpTime.header("Date");
      int day, year, hh, mm, ss;
      char monStr[4] = {0};
      if (sscanf(dateHeader.c_str(), "%*[^,], %d %3s %d %d:%d:%d", &day, monStr, &year, &hh, &mm, &ss) == 6) {
        const char* meses = "JanFebMarAprMayJunJulAugSepOctNovDec";
        const char* pos = strstr(meses, monStr);
        if (pos != nullptr) {
          int month = ((pos - meses) / 3) + 1;
          time_t epoch = utcToEpoch(year, month, day, hh, mm, ss);
          struct timeval tv = { .tv_sec = epoch, .tv_usec = 0 };
          settimeofday(&tv, nullptr);
          httpTime.end();
          return true;
        }
      }
    }
    httpTime.end();
  }
  return false;
}

void configurarTLSConHoraNTP() {
  configTime(-3 * 3600, 0, "pool.ntp.org", "time.google.com");
  Serial.print("Sincronizando reloj para TLS");
  time_t now = time(nullptr);
  int intentos = 0;
  while (now < 1700000000 && intentos < 12) {
    delay(300);
    Serial.print(".");
    now = time(nullptr);
    intentos++;
  }
  Serial.println();

  // Respaldo por HTTP si el hotspot bloquea el puerto UDP 123 (NTP)
  if (now < 1700000000) {
    Serial.println("NTP bloqueado por la red, obteniendo hora por HTTP...");
    sincronizarHoraPorHttp();
    now = time(nullptr);
  }

  Serial.print("Hora del sistema: ");
  Serial.println(ctime(&now));

  certFirebase.append(ROOT_CA_FIREBASE);
  clientSecure.setTrustAnchors(&certFirebase);
}

bool autenticarDispositivoFirebase() {
  if (WiFi.status() != WL_CONNECTED) return false;

  clientSecure.stop();
  HTTPClient http;
  http.setReuse(false);
  http.setTimeout(6000);

  String authUrl = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + String(FIREBASE_API_KEY);

  JsonDocument reqDoc;
  reqDoc["email"]             = DEVICE_EMAIL;
  reqDoc["password"]          = DEVICE_PASS;
  reqDoc["returnSecureToken"] = true;

  String reqBody;
  serializeJson(reqDoc, reqBody);

  if (http.begin(clientSecure, authUrl)) {
    http.addHeader("Content-Type", "application/json");
    int code = http.POST(reqBody);

    if (code == 200) {
      String resp = http.getString();
      http.end();
      clientSecure.stop();

      JsonDocument respDoc;
      DeserializationError err = deserializeJson(respDoc, resp);
      if (!err && respDoc["idToken"].is<const char*>()) {
        firebaseIdToken = respDoc["idToken"].as<String>();
        tUltimoLoginFirebase = millis();
        Serial.println("[AUTH] Token Firebase obtenido correctamente.");
        return true;
      }
    } else {
      char sslErr[128];
      clientSecure.getLastSSLError(sslErr, sizeof(sslErr));
      Serial.println("[AUTH] Error HTTP " + String(code) + " | SSL: " + String(sslErr));
      if (code > 0) Serial.println(http.getString());
      http.end();
      clientSecure.stop();
    }
  }
  return false;
}

// ==========================================
// 7. CONSTRUCCIÓN JSON Y SINCRONIZACIÓN SEGURA
// ==========================================
String construirJsonEstado() {
  String st = "ARMADO";
  unsigned long calRest = 0;

  if (estadoActual == CALIBRANDO) {
    st = "CALIBRANDO";
    unsigned long trans = millis() - tInicioSistema;
    calRest = (trans < TIEMPO_CALIBRACION_MS) ? (TIEMPO_CALIBRACION_MS - trans) / 1000 : 0;
  } else if (estadoActual == DESARMADO) {
    st = "DESARMADO";
  } else if (estadoActual == ALARMA) {
    st = "ALARMA";
  }

  unsigned long segPIR = (millis() - tCambioPIR) / 1000;

  JsonDocument doc;
  doc["estado"]      = st;
  doc["calRestante"] = calRest;
  doc["causa"]       = causaAlarma;
  doc["uptime"]      = formatoUptime(millis());

  JsonObject pir = doc["pir"].to<JsonObject>();
  pir["high"] = (estadoActualPIR == HIGH);
  pir["seg"]  = segPIR;
  pir["cnt"]  = isrConteoPIR;
  pir["ok"]   = pirSaludOK;
  pir["diag"] = mensajeDiagPIR;

  JsonObject son = doc["son"].to<JsonObject>();
  son["high"]  = (estadoActualSonido == HIGH);
  son["a0"]    = valorA0Actual;
  son["base"]  = lineaBaseA0;
  son["delta"] = picoDeltaA0;
  son["cnt"]   = isrConteoSonido;
  son["ok"]    = sonidoSaludOK;
  son["diag"] = mensajeDiagSonido;

  JsonArray logs = doc["logs"].to<JsonArray>();
  for (int i = 0; i < cantidadLog; i++) {
    JsonObject item = logs.add<JsonObject>();
    item["t"] = historial[i].tiempo;
    item["c"] = historial[i].categoria;
    item["m"] = historial[i].texto;
  }

  String jsonSalida;
  serializeJson(doc, jsonSalida);
  picoDeltaA0 = 0;
  return jsonSalida;
}

void sincronizarFirebase() {
  if (WiFi.status() != WL_CONNECTED) return;

  if (firebaseIdToken.isEmpty() || (millis() - tUltimoLoginFirebase >= RENOVAR_TOKEN_MS)) {
    if (!autenticarDispositivoFirebase()) return;
  }

  // 1. Subir estado autenticado a /alarma/status.json
  clientSecure.stop();
  {
    HTTPClient httpPut;
    httpPut.setReuse(false);
    httpPut.setTimeout(5000);

    String urlStatus = String(FIREBASE_URL) + "/alarma/status.json?auth=" + firebaseIdToken;
    if (httpPut.begin(clientSecure, urlStatus)) {
      httpPut.addHeader("Content-Type", "application/json");
      int codePut = httpPut.PUT(construirJsonEstado());
      if (codePut == 401) {
        Serial.println("[FIREBASE] Token expirado (401), renovando...");
        firebaseIdToken = "";
      } else if (codePut != 200) {
        char sslErr[128];
        clientSecure.getLastSSLError(sslErr, sizeof(sslErr));
        Serial.println("[FIREBASE] Error PUT HTTP " + String(codePut) + " | SSL: " + String(sslErr));
      }
      httpPut.end();
    }
  }
  clientSecure.stop();

  if (estadoActual == ALARMA && (millis() - tInicioAlarma < 3000)) return;

  // 2. Leer y consumir comando autenticado en /alarma/cmd.json
  String urlCmd = String(FIREBASE_URL) + "/alarma/cmd.json?auth=" + firebaseIdToken;
  String payload = "";
  {
    HTTPClient httpGet;
    httpGet.setReuse(false);
    httpGet.setTimeout(5000);

    if (httpGet.begin(clientSecure, urlCmd)) {
      int codeGet = httpGet.GET();
      if (codeGet == 200) {
        payload = httpGet.getString();
      } else if (codeGet == 401) {
        firebaseIdToken = "";
      }
      httpGet.end();
    }
  }
  clientSecure.stop();

  if (payload != "" && payload != "null" && payload.length() > 2) {
    JsonDocument cmdDoc;
    DeserializationError err = deserializeJson(cmdDoc, payload);

    if (!err && cmdDoc["a"].is<const char*>()) {
      String accion = cmdDoc["a"].as<String>();
      int valor     = cmdDoc["v"] | 0;

      HTTPClient httpDel;
      httpDel.setReuse(false);
      httpDel.setTimeout(5000);
      if (httpDel.begin(clientSecure, urlCmd)) {
        httpDel.sendRequest("DELETE");
        httpDel.end();
      }
      clientSecure.stop();

      ejecutarAccion(accion, valor);
    }
  }
}

// ==========================================
// 8. SETUP Y LOOP PRINCIPAL
// ==========================================
void setup() {
  Serial.begin(115200);
  delay(100);

  pinMode(LED_BUILTIN, OUTPUT);
  digitalWrite(LED_BUILTIN, HIGH);
  pinMode(PIN_SONIDO_DIG, INPUT);
  pinMode(PIN_PIR, INPUT);
  pinMode(PIN_ZUMBADOR, OUTPUT);
  digitalWrite(PIN_ZUMBADOR, LOW);

  WiFi.persistent(false);
  WiFi.mode(WIFI_STA);
  WiFi.setSleepMode(WIFI_NONE_SLEEP);
  WiFi.begin(WIFI_SSID, WIFI_PASS);

  Serial.print("\nConectando a Wi-Fi");
  while (WiFi.status() != WL_CONNECTED) {
    delay(400);
    Serial.print(".");
  }
  Serial.println("\nConectado! IP local: " + WiFi.localIP().toString());
  digitalWrite(LED_BUILTIN, LOW);

  configurarTLSConHoraNTP();
  autenticarDispositivoFirebase();

  attachInterrupt(digitalPinToInterrupt(PIN_PIR), manejarInterrupcionPIR, RISING);
  attachInterrupt(digitalPinToInterrupt(PIN_SONIDO_DIG), manejarInterrupcionSonido, RISING);

  tInicioSistema = millis();
  tCambioPIR     = millis();
  tCambioSonido  = millis();
  lineaBaseA0    = analogRead(PIN_SONIDO_ANA);

  agregarLog("SISTEMA", "TLS + Auth activos. Calibrando (10s)");
}

void loop() {
  yield();
  unsigned long ahora = millis();

  // 1. Fin de calibración inicial (10 segundos)
  if (estadoActual == CALIBRANDO && (ahora - tInicioSistema >= TIEMPO_CALIBRACION_MS)) {
    if (muestrasCalA0 > 0) {
      lineaBaseA0 = sumaCalibracionA0 / muestrasCalA0;
    }
    estadoActual       = ARMADO;
    tBloqueoHasta      = ahora + 1000;
    forzarSyncFirebase = true;
    agregarLog("SISTEMA", "Calibración lista (Base A0=" + String(lineaBaseA0) + "). ARMADO");
    bipConfirmacion(1600, 80);
    delay(50);
    bipConfirmacion(2100, 80);
  }

  // 2. Gestión del sensor PIR
  int lecturaPIR = digitalRead(PIN_PIR);
  if (lecturaPIR != estadoActualPIR) {
    estadoActualPIR = lecturaPIR;
    tCambioPIR = ahora;
  }

  if (isrEventoPIR) {
    isrEventoPIR = false;
    if (estadoActual == ARMADO || estadoActual == ALARMA) {
      activarAlarma("MOVIMIENTO (PIR)");
    }
  }

  if (estadoActualPIR == HIGH && (ahora - tCambioPIR > 40000)) {
    if (pirSaludOK) {
      pirSaludOK = false;
      mensajeDiagPIR = "Retenido >40s (Bajar Tx o alejar WiFi)";
      agregarLog("SENSOR", "Alerta PIR: señal HIGH continua >40s");
    }
  } else {
    pirSaludOK = true;
    mensajeDiagPIR = "Señal estable";
  }

  // 3. Gestión del sensor de sonido
  int lecturaDigSon = digitalRead(PIN_SONIDO_DIG);
  if (lecturaDigSon != estadoActualSonido) {
    estadoActualSonido = lecturaDigSon;
    tCambioSonido = ahora;
  }

  bool disparoSonido = false;
  if (isrEventoSonido) {
    isrEventoSonido = false;
    disparoSonido = true;
  }

  if (ahora - tUltimoMuestreo >= INTERVALO_MUESTREO_MS) {
    tUltimoMuestreo = ahora;
    valorA0Actual = analogRead(PIN_SONIDO_ANA);

    if (estadoActual == CALIBRANDO) {
      sumaCalibracionA0 += valorA0Actual;
      muestrasCalA0++;
    } else {
      int delta = abs(valorA0Actual - lineaBaseA0);
      if (delta > picoDeltaA0) picoDeltaA0 = delta;
      if (delta >= umbralDeltaA0) {
        disparoSonido = true;
        isrConteoSonido++;
      }
    }
  }

  if (disparoSonido && (estadoActual == ARMADO || estadoActual == ALARMA)) {
    activarAlarma("RUIDO FUERTE (KY-037)");
  }

  if (estadoActualSonido == HIGH && (ahora - tCambioSonido > 5000)) {
    if (sonidoSaludOK) {
      sonidoSaludOK = false;
      mensajeDiagSonido = "DO saturado (Girar tornillo azul a izq.)";
      agregarLog("SENSOR", "Alerta KY-037: salida digital saturada");
    }
  } else if (valorA0Actual <= 5 || valorA0Actual >= 1020) {
    sonidoSaludOK = false;
    mensajeDiagSonido = "A0 en extremo (Revisar cable AO)";
  } else {
    sonidoSaludOK = true;
    mensajeDiagSonido = "Normal";
  }

  // 4. Control de sirena en estado ALARMA
  if (estadoActual == ALARMA) {
    if (ahora - tUltimoTono >= INTERVALO_SIRENA_MS) {
      tUltimoTono = ahora;
      tonoAgudo = !tonoAgudo;
      tone(PIN_ZUMBADOR, tonoAgudo ? 2500 : 1800);
    }
    if (ahora - tInicioAlarma >= DURACION_SIRENA_MS) {
      noTone(PIN_ZUMBADOR);
      estadoActual       = ARMADO;
      causaAlarma        = "Ninguna";
      tBloqueoHasta      = ahora + COOLDOWN_DISPARO_MS;
      forzarSyncFirebase = true;
      agregarLog("SISTEMA", "Sirena finalizada. Vigilancia reanudada");
    }
  }

  // 5. Envío y lectura de comandos autenticados en Firebase
  if (forzarSyncFirebase || (ahora - tUltimoFirebase >= INTERVALO_FIREBASE_MS)) {
    tUltimoFirebase    = ahora;
    forzarSyncFirebase = false;
    sincronizarFirebase();
  }
}

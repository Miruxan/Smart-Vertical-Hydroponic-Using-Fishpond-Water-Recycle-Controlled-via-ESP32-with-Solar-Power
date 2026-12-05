#include <WiFi.h>
#include <Firebase_ESP_Client.h>
#include <Wire.h>
#include "addons/TokenHelper.h"
#include "addons/RTDBHelper.h"

#include "secrets.h"  // WIFI_SSID, WIFI_PASSWORD, API_KEY, DATABASE_URL (see secrets.example.h)

FirebaseData fbdo;
FirebaseAuth auth;
FirebaseConfig config;

unsigned long sendDataPrevMillis = 0;
bool signupOK = false;
bool motor1Status = false;
bool motor2Status = false;
int a;
int b;
int c;

//Output & Input pin
#define tdsPin 35
#define phPin 32
#define waterSensorPin 34
#define ENA 33
#define ENB 25

#define dt 500

float tdsValue;
float tdsSensor;

float phValue;
float phSensor;

int waterSensorState;
int delayPump1;
int delayPump2;

void setup() {
  Serial.begin(115200); // Start the serial communication
  pinMode(phPin, INPUT);
  pinMode(tdsPin, INPUT);
  pinMode(waterSensorPin, INPUT);
  pinMode(ENA, OUTPUT);
  pinMode(ENB, OUTPUT);

  //To connect to wifi & firebase
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  Serial.print("Connecting to WiFi ..");
  while (WiFi.status() != WL_CONNECTED) {
    Serial.print('.');
    delay(1000);
  }
  Serial.println(WiFi.localIP());
  Serial.println();

  config.api_key = API_KEY;

  //  auth.user.email = USER_EMAIL;
  //  auth.user.password = USER_PASSWORD;

  config.database_url = DATABASE_URL;

  if (Firebase.signUp(&config, &auth, "", "")) {
    Serial.println("SignUp OK");
    signupOK = true;
  } else {
    Serial.printf("%s\n", config.signer.signupError.message.c_str());
  }

  config.token_status_callback = tokenStatusCallback;
  Firebase.begin(&config, &auth);
  Firebase.reconnectWiFi(true);
}

void loop() {

  //-----------------------Send Data to RTDB--------------------------------------------

  if (Firebase.ready() && signupOK && (millis() - sendDataPrevMillis > 10000 || sendDataPrevMillis == 0)) {
    sendDataPrevMillis = millis();
    
//For Sensor A, PH Sensor
    if (Firebase.RTDB.setInt(&fbdo, "ESP32/Sensor/a", phValue)) {
      Serial.println(); Serial.print(phValue);
      Serial.print(" - successfully saved to: " + fbdo.dataPath());
      Serial.println(" (" + fbdo.dataType() + ")");
    } else {
      Serial.println("FAILED: " + fbdo.errorReason());
    }

//For Sensor B, TDS Sensor
    if (Firebase.RTDB.setInt(&fbdo, "ESP32/Sensor/b", tdsValue)) {
      Serial.println(); Serial.print(tdsValue);
      Serial.print(" - successfully saved to: " + fbdo.dataPath());
      Serial.println(" (" + fbdo.dataType() + ")");
    } else {
      Serial.println("FAILED: " + fbdo.errorReason());
    }

//For Sensor C, Water Level Sensor
    if (Firebase.RTDB.setInt(&fbdo, "ESP32/Sensor/c", waterSensorState)) {
      Serial.println(); Serial.print(waterSensorState);
      Serial.print(" - successfully saved to: " + fbdo.dataPath());
      Serial.println(" (" + fbdo.dataType() + ")");
    } else {
      Serial.println("FAILED: " + fbdo.errorReason());
    }
  }

  //--------------------------Read data from a RTDB to control motor-----------------------//

//For Motor1
  if (Firebase.RTDB.getBool(&fbdo, "ESP32/Motor1/digital")) {
    if (fbdo.dataType() == "boolean") {
      motor1Status = fbdo.boolData();
      Serial.println("Successful READ from " + fbdo.dataPath() + ": " + motor1Status + " (" + fbdo.dataType() + ")");
      if(motor1Status == true){
        digitalWrite(ENB, HIGH);
      }else{
        digitalWrite(ENB, LOW);
      }
    } else {
      Serial.print("FAILED: " + fbdo.errorReason());
    }
    delay(dt);
  }

//For Motor2
  if (Firebase.RTDB.getBool(&fbdo, "ESP32/Motor2/digital")) {
    if (fbdo.dataType() == "boolean") {
      motor2Status = fbdo.boolData();
      Serial.println("Successful READ from " + fbdo.dataPath() + ": " + motor2Status + " (" + fbdo.dataType() + ")");
      if(motor2Status == true){
        digitalWrite(ENA, HIGH);
      }else{
        digitalWrite(ENA, LOW);
      }
      
    } else {
      Serial.print("FAILED: " + fbdo.errorReason());
    }
    delay(dt);
  }
  
  //For TDS Sensor
  tdsSensor = analogRead(tdsPin); // Read the analog value from the TDS sensor pin
  tdsValue = map(tdsSensor, 0, 4095, 0, 1000); //Scalling to 1000ppm as max value
  Serial.print("TDS Value: "); // Print the TDS value to the serial monitor
  Serial.print(tdsValue);
  Serial.print(" ppm");
  Serial.print("  | ");
  delay(dt);

  //For PH Sensor
  phSensor = analogRead(phPin); //Read the analog value from the pH sensor
  phValue = (5.0 * phSensor / 800.0) * 3.5 + 7 ; //Convert the analog value to pH value
  Serial.print("pH value: "); //Print the pH value to the serial monitor
  Serial.print(phValue);
  Serial.print("  | ");
  delay(dt);

  //For Water Level Sensor
  waterSensorState = digitalRead(waterSensorPin);
  Serial.print("waterLevel: ");
  Serial.println(waterSensorState);
  delay(dt);
  
}

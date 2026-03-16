#ifdef I2C_BUFFER_LENGTH
#undef I2C_BUFFER_LENGTH
#endif

#include <ESP8266WiFi.h>
#include "ThingSpeak.h"
#include <Wire.h>
#include <RTClib.h>
#include <TinyGPS++.h>
#include <SoftwareSerial.h>
#include <OneWire.h>
#include <DallasTemperature.h>
#include <MAX30105.h>
#include <heartRate.h>

#define DS18B20_PIN  2
#define GPS_RX_PIN   14
#define GPS_TX_PIN   12
#define MPU_ADDR     0x68

const char* ssid     = "Galaxy S23 FE 9F7E";
const char* password = "Ruturaj@1234";

WiFiClient client;

unsigned long channelID   = 3299576;
const char*   writeAPIKey = "WEB01X31JLCF1T13";

RTC_DS3231 rtc;
SoftwareSerial gpsSerial(GPS_RX_PIN, GPS_TX_PIN);
TinyGPSPlus gps;
OneWire oneWire(DS18B20_PIN);
DallasTemperature tempSensor(&oneWire);
MAX30105 particleSensor;

bool rtcOK=false;
bool mpuOK=false;
bool ds18OK=false;
bool gpsOK=false;
bool maxOK=false;

float tempC=0;
float tempF=0;

float accelX=0;
float accelY=0;
float accelZ=0;

float gyroX=0;
float gyroY=0;
float gyroZ=0;

float mpuTemp=0;

double gpsLat=0;
double gpsLng=0;
float gpsSpeed=0;
int gpsSats=0;
bool gpsFixed=false;

long irValue=0;
long redValue=0;

float bpm=0;
int avgBpm=0;
float spo2=0;

bool fallDetected=false;

const byte RATE_SIZE=4;
byte rates[RATE_SIZE];
byte rateSpot=0;
long lastBeat=0;

unsigned long lastSensorRead=0;
#define SENSOR_INTERVAL 20000


bool i2cPing(byte addr){
Wire.beginTransmission(addr);
return (Wire.endTransmission()==0);
}


bool checkRTC(){
Serial.print("[CHECK] RTC...");
if(!rtc.begin()) return false;
return true;
}


bool checkMPU(){

Serial.print("[CHECK] MPU6050...");

Wire.beginTransmission(MPU_ADDR);
Wire.write(0x6B);
Wire.write(0);
Wire.endTransmission(true);

delay(100);

Wire.beginTransmission(MPU_ADDR);
Wire.write(0x6B);
Wire.endTransmission(false);

Wire.requestFrom((uint8_t)MPU_ADDR,(size_t)1,true);

byte val=Wire.read();

if(val==0){
Serial.println("OK");
return true;
}

Serial.println("FAILED");
return false;
}


bool checkDS18(){

Serial.print("[CHECK] DS18B20...");

tempSensor.begin();

if(tempSensor.getDeviceCount()==0){
Serial.println("NOT FOUND");
return false;
}

Serial.println("OK");
return true;

}


bool checkGPS(){

Serial.print("[CHECK] GPS...");

gpsSerial.begin(9600);

unsigned long start=millis();
int bytes=0;

while(millis()-start<2000){
if(gpsSerial.available()){
gpsSerial.read();
bytes++;
}
}

if(bytes>0){
Serial.println("OK");
return true;
}

Serial.println("NO DATA");
return false;

}


bool checkMAX(){

Serial.print("[CHECK] MAX30102...");

if(!particleSensor.begin(Wire)){
Serial.println("FAILED");
return false;
}

particleSensor.setup();
Serial.println("OK");
return true;

}



void runFullCheck(){

rtcOK=checkRTC();
mpuOK=checkMPU();
ds18OK=checkDS18();
gpsOK=checkGPS();
maxOK=checkMAX();

}



void readMPU(){

if(!mpuOK) return;

Wire.beginTransmission(MPU_ADDR);
Wire.write(0x3B);
Wire.endTransmission(false);

Wire.requestFrom((uint8_t)MPU_ADDR,(size_t)14,true);

int16_t ax=Wire.read()<<8|Wire.read();
int16_t ay=Wire.read()<<8|Wire.read();
int16_t az=Wire.read()<<8|Wire.read();

Wire.read();Wire.read();

int16_t gx=Wire.read()<<8|Wire.read();
int16_t gy=Wire.read()<<8|Wire.read();
int16_t gz=Wire.read()<<8|Wire.read();

accelX=ax/16384.0;
accelY=ay/16384.0;
accelZ=az/16384.0;

gyroX=gx/131.0;
gyroY=gy/131.0;
gyroZ=gz/131.0;

float total=sqrt(accelX*accelX+accelY*accelY+accelZ*accelZ);

if(total>2.0){
fallDetected=true;
Serial.println("*** FALL DETECTED ***");
}else{
fallDetected=false;
}

}



void readMAX(){

if(!maxOK) return;

irValue=particleSensor.getIR();
redValue=particleSensor.getRed();

if(checkForBeat(irValue)){

long delta=millis()-lastBeat;
lastBeat=millis();

bpm=60/(delta/1000.0);

if(bpm>20 && bpm<255){

rates[rateSpot++]=(byte)bpm;
rateSpot%=RATE_SIZE;

avgBpm=0;

for(byte x=0;x<RATE_SIZE;x++)
avgBpm+=rates[x];

avgBpm/=RATE_SIZE;

}
}

if(irValue>50000){

float ratio=(float)redValue/(float)irValue;
spo2=110-25*ratio;

if(spo2>100) spo2=100;
if(spo2<80) spo2=80;

}

}



void readAllSensors(){

if(ds18OK){

tempSensor.requestTemperatures();
float t=tempSensor.getTempCByIndex(0);

if(t!=DEVICE_DISCONNECTED_C){
tempC=t;
tempF=tempC*9/5+32;
}

}

readMPU();
readMAX();

while(gpsSerial.available())
gps.encode(gpsSerial.read());

if(gps.location.isValid()){

gpsLat=gps.location.lat();
gpsLng=gps.location.lng();
gpsSpeed=gps.speed.kmph();
gpsSats=gps.satellites.value();

gpsFixed=true;

}

}



void printSerial(){

Serial.println("------ DATA ------");

Serial.print("Temp: ");
Serial.println(tempC);

Serial.print("BPM: ");
Serial.println(bpm);

Serial.print("SpO2: ");
Serial.println(spo2);

Serial.print("Accel: ");
Serial.print(accelX); Serial.print(" ");
Serial.print(accelY); Serial.print(" ");
Serial.println(accelZ);

Serial.print("GPS: ");
Serial.print(gpsLat); Serial.print(",");
Serial.println(gpsLng);

Serial.println("------------------");

}



void sendToThingSpeak(){

if(WiFi.status()!=WL_CONNECTED) return;

ThingSpeak.setField(1,tempF);
ThingSpeak.setField(2,accelX);
ThingSpeak.setField(3,accelY);
ThingSpeak.setField(4,accelZ);
ThingSpeak.setField(5,(float)gpsLat);
ThingSpeak.setField(6,(float)gpsLng);
ThingSpeak.setField(7,gpsSpeed);
ThingSpeak.setField(8,bpm);

ThingSpeak.writeFields(channelID,writeAPIKey);

}



void setup(){

Serial.begin(115200);

Wire.begin(4,5);

WiFi.begin(ssid,password);

while(WiFi.status()!=WL_CONNECTED){
delay(500);
Serial.print(".");
}

Serial.println("WiFi Connected");

ThingSpeak.begin(client);

runFullCheck();

}



void loop(){

unsigned long now=millis();

readMPU();
readMAX();

while(gpsSerial.available())
gps.encode(gpsSerial.read());

if(now-lastSensorRead>=SENSOR_INTERVAL){

lastSensorRead=now;

readAllSensors();
printSerial();
sendToThingSpeak();

}
}
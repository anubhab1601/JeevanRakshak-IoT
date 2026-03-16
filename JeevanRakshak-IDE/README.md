# JeevanRakshak Firmware

Firmware sketch for the JeevanRakshak IoT node. The code reads vitals and motion data, detects fall-like events, and pushes telemetry to ThingSpeak.

## Main Responsibilities

- Read DS18B20 body temperature
- Read MAX30102 IR/Red values and estimate BPM/SpO2
- Read MPU6050 acceleration/gyro values and flag strong impacts
- Parse GPS location/speed/satellites from TinyGPS++
- Publish fields to ThingSpeak on fixed intervals

## Hardware and Interfaces

- DS18B20 (1-Wire)
- MAX30102 (I2C)
- MPU6050 (I2C)
- GPS module (SoftwareSerial UART)
- RTC DS3231 (I2C)

## Required Arduino Libraries

- ThingSpeak
- RTClib
- TinyGPSPlus
- OneWire
- DallasTemperature
- MAX30105
- heartRate (for beat detection helper)

Install these using Arduino Library Manager before upload.

## Upload Steps

1. Open `JeevanRakshak.ino` in Arduino IDE.
2. Select board and COM port.
3. Update Wi-Fi SSID/password and ThingSpeak channel credentials.
4. Verify and upload.
5. Open Serial Monitor at 115200 baud.

## Data Push Schedule

- Sensor interval is configured at 20 seconds (`SENSOR_INTERVAL = 20000`).
- Data is sent to ThingSpeak fields 1-8.

## Security Note

Do not commit real Wi-Fi passwords, API keys, or personal tokens in source files. Use test credentials during development and rotate exposed keys immediately.

# JeevanRakshak-IoT

JeevanRakshak-IoT is an end-to-end smart health monitoring platform that combines wearable/edge hardware, Android, and web technologies into one emergency-aware system.

This repository contains three coordinated products:

- JeevanRakshak-app: Native Android app (Jetpack Compose + Firebase)
- JeevanRakshak-IDE: IoT firmware sketch for ESP8266/ESP32-style sensor node
- JeevanRakshak-web: Next.js dashboard and API surface for monitoring and alerts

## What This System Does

- Collects vitals such as heart rate, SpO2, temperature, acceleration, and GPS location.
- Detects potential fall conditions from IMU acceleration patterns.
- Streams data to cloud services (ThingSpeak/Firebase).
- Provides real-time views and alert workflows through mobile and web interfaces.
- Supports emergency communication flows through SMTP-backed API routes.

## Repository Layout

```text
JeevanRakshak-IoT/
|- JeevanRakshak-app/     # Android client
|- JeevanRakshak-IDE/     # Firmware sketch and hardware logic
|- JeevanRakshak-web/     # Web dashboard + backend API routes
```

## Quick Start

### 1) Web Dashboard

```bash
cd JeevanRakshak-web
npm install
npm run dev
```

Open http://localhost:3000

### 2) Android App

```bash
cd JeevanRakshak-app
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
cd JeevanRakshak-app
.\gradlew.bat assembleDebug
```

### 3) Firmware

Open `JeevanRakshak-IDE/JeevanRakshak.ino` in Arduino IDE, install required libraries, set Wi-Fi and ThingSpeak credentials, and upload to the board.

## Security Notes

- Keep API keys, SMTP credentials, Wi-Fi credentials, and cloud secrets out of git.
- The web app already ignores `.env*`; use `JeevanRakshak-web/.env.local` for local secrets.
- Rotate any credentials that were ever hardcoded during development.

## Component Docs

- Android app details: `JeevanRakshak-app/README.md`
- Firmware details: `JeevanRakshak-IDE/README.md`
- Web details: `JeevanRakshak-web/README.md`

## Suggested Development Flow

1. Bring up firmware and confirm ThingSpeak writes.
2. Run web dashboard and validate live data rendering.
3. Build Android app and validate Firebase auth + charts.
4. Test alert endpoints with real SMTP app passwords.

## License

Add your preferred license file (`LICENSE`) for open-source publishing.

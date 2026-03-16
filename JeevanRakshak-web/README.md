# JeevanRakshak Web

Web dashboard and API layer for the JeevanRakshak IoT ecosystem, built with Next.js.

## Features

- Authentication-backed pages for users
- Dashboard views for vitals and trend monitoring
- ThingSpeak-backed real-time data pulling
- API routes for alert and report email dispatch

## Tech Stack

- Next.js (App Router)
- React + TypeScript
- Firebase SDK
- Recharts
- NodeMailer

## Prerequisites

- Node.js 20+
- npm 10+

## Install and Run

```bash
cd JeevanRakshak-web
npm install
npm run dev
```

Open http://localhost:3000

## Environment Variables

Create `.env.local` inside this folder:

```env
NEXT_PUBLIC_FIREBASE_API_KEY=
NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN=
NEXT_PUBLIC_FIREBASE_PROJECT_ID=
NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET=
NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID=
NEXT_PUBLIC_FIREBASE_APP_ID=

NEXT_PUBLIC_THINGSPEAK_CHANNEL_ID=
NEXT_PUBLIC_THINGSPEAK_API_KEY=

SMTP_EMAIL=
SMTP_PASSWORD=
```

## Useful Scripts

- `npm run dev` - start development server
- `npm run build` - create production build
- `npm run start` - run production server
- `npm run lint` - run ESLint

## Project Structure

```text
src/
|- app/          # Pages + API routes
|- components/   # Shared UI components
|- context/      # Auth/theme providers
|- lib/          # Firebase, Firestore, prediction helpers
```

## Security Notes

- `.env*` is gitignored in this folder.
- Keep SMTP and Firebase credentials private.
- Use app-passwords for SMTP accounts, not primary account passwords.

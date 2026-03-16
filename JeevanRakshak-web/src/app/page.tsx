"use client";
import React from "react";
import Link from "next/link";
import Navbar from "@/components/Navbar";
import Footer from "@/components/Footer";

const FEATURES = [
  { icon: "❤️", color: "#f87171", bg: "rgba(248,113,113,0.1)", title: "Heart Rate & SpO₂", desc: "Continuous monitoring via MAX30102 optical sensor with real-time pulse oximetry and heart rate tracking." },
  { icon: "🌡️", color: "#fbbf24", bg: "rgba(251,191,36,0.1)", title: "Temperature Sensing", desc: "Precision body temperature measurement using DS18B20 digital sensor with ±0.5°C accuracy." },
  { icon: "⚡", color: "#7c6af7", bg: "rgba(124,106,247,0.1)", title: "Fall Detection", desc: "MPU6050 accelerometer & gyroscope detects falls instantly and triggers emergency alerts." },
  { icon: "📍", color: "#4fc3f7", bg: "rgba(79,195,247,0.1)", title: "GPS Location", desc: "NEO-6M GPS module provides real-time patient location for emergency response." },
  { icon: "🤖", color: "#34d399", bg: "rgba(52,211,153,0.1)", title: "AI Predictions", desc: "Advanced Machine Learning models predict health conditions across 13 categories." },
  { icon: "☁️", color: "#4f9eff", bg: "rgba(79,158,255,0.1)", title: "Cloud Sync", desc: "Real-time data streaming to ThingSpeak cloud with live dashboard and historical analytics." },
];

const DEVICES = [
  {
    icon: "🔌", name: "ESP32", color: "#4f9eff",
    desc: "Main microcontroller - dual-core 240 MHz",
    bullets: ["Built-in WiFi 802.11 b/g/n", "Bluetooth 4.2 / BLE", "Drives all sensor modules", "Over-the-air (OTA) updates"],
  },
  {
    icon: "❤️", name: "MAX30102", color: "#f87171",
    desc: "Optical pulse oximetry & heart rate",
    bullets: ["Red + IR LED measurement", "Heart rate: 30-300 bpm", "SpO₂: 70-100% accuracy", "I²C interface, 1.8 V supply"],
  },
  {
    icon: "🌡️", name: "DS18B20", color: "#fbbf24",
    desc: "1-Wire digital temperature sensor",
    bullets: ["Range: -55 °C to +125 °C", "Accuracy: ±0.5 °C", "1-Wire protocol, waterproof", "9-12 bit configurable resolution"],
  },
  {
    icon: "🔄", name: "MPU6050", color: "#7c6af7",
    desc: "6-axis IMU for fall detection",
    bullets: ["3-axis accelerometer (±16 g)", "3-axis gyroscope (±2000 °/s)", "I²C interface, DMP on-chip", "Fall threshold alert interrupt"],
  },
  {
    icon: "📡", name: "NEO-6M", color: "#34d399",
    desc: "GPS navigation module",
    bullets: ["Position accuracy: 2.5 m CEP", "Cold start: 27 s, hot: 1 s", "UART interface, 9600 baud", "Supports NMEA 0183 protocol"],
  },
  {
    icon: "⏰", name: "RTC DS3231", color: "#4fc3f7",
    desc: "Precision real-time clock module",
    bullets: ["Accuracy: ±2 ppm (0-+40 °C)", "I²C interface, battery backup", "Timestamps every data packet", "32 kHz output & alarm pins"],
  },
];

export default function HomePage() {
  return (
    <>
      <Navbar />

      {/* ── HERO ── */}
      <section className="hero">
        <div className="hero-bg-orb hero-bg-orb-1" />
        <div className="hero-bg-orb hero-bg-orb-2" />
        <div className="container" style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 60, alignItems: "center" }}>
          <div className="hero-content fade-up">
            <div className="hero-badge">
              <div className="badge-dot" />
              Live IoT Health Monitoring System
            </div>
            <h1 className="hero-title">
              Smart Health Monitoring<br />
              <span className="gradient-text">Powered by IoT & AI</span>
            </h1>
            <p className="hero-subtitle">
              Real-time vital signs monitoring using ESP32, MAX30102, DS18B20, and MPU6050. Powered by ThingSpeak cloud and AI-driven health predictions.
            </p>
            <div className="hero-cta">
              <Link href="/register" className="btn btn-primary" style={{ fontSize: "16px", padding: "13px 28px" }}>
                Get Started Free
              </Link>
              <Link href="/dashboard" className="btn btn-secondary" style={{ fontSize: "16px", padding: "13px 28px" }}>
                View Dashboard
              </Link>
            </div>
            <div className="hero-stats">
              {[["13+", "Health Conditions"], ["99.95%", "Fall Detection"], ["6", "IoT Sensors"], ["Live", "ThingSpeak Sync"]].map(([n, l]) => (
                <div key={l} className="stat-item">
                  <div className="stat-number">{n}</div>
                  <div className="stat-label">{l}</div>
                </div>
              ))}
            </div>
          </div>

          {/* Right: Device Capabilities Showcase */}
          <div className="hero-visual fade-up-2">
            <div className="hero-device-card" style={{ padding: "32px 28px", backdropFilter: "blur(24px)", boxShadow: "0 24px 64px rgba(0,0,0,0.06)" }}>
              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 28 }}>
                <div>
                  <h3 style={{ fontSize: 18, fontWeight: 800, margin: 0, color: "var(--text-primary)" }}>Device Capabilities</h3>
                  <div style={{ fontSize: 13, color: "var(--text-secondary)", marginTop: 4 }}>What our IoT hardware can do</div>
                </div>
                <div style={{ width: 44, height: 44, borderRadius: 12, background: "var(--bg-secondary)", display: "flex", alignItems: "center", justifyContent: "center", fontSize: 22 }}>
                  ⚡
                </div>
              </div>

              <div style={{ display: "flex", flexDirection: "column", gap: 16 }}>
                {[
                  { icon: "❤️", title: "Continuous Vitals Sync", desc: "Real-time HR, SpO₂, Blood Pressure & Temp monitoring.", color: "#f87171" },
                  { icon: "🧠", title: "Advanced AI Prediction", desc: "Detects patterns to predict health risks instantly.", color: "#4f9eff" },
                  { icon: "🚨", title: "Automated Fall Detection", desc: "Identifies impacts and triggers emergency protocols.", color: "#fbbf24" },
                  { icon: "📍", title: "Emergency GPS Tracking", desc: "Pinpoints exact location for immediate response.", color: "#34d399" },
                  { icon: "☁️", title: "Cloud Integration", desc: "Securely logs historical data to the cloud.", color: "#7c6af7" },
                ].map((feat, i) => (
                  <div key={i} style={{ display: "flex", alignItems: "center", gap: 16, padding: "12px", borderRadius: 12, background: "var(--bg-secondary)", border: "1px solid var(--border)", transition: "all 0.3s ease" }}>
                    <div style={{ width: 40, height: 40, borderRadius: 10, background: `${feat.color}15`, color: feat.color, display: "flex", alignItems: "center", justifyContent: "center", fontSize: 18, flexShrink: 0 }}>
                      {feat.icon}
                    </div>
                    <div>
                      <div style={{ fontSize: 14, fontWeight: 700, color: "var(--text-primary)" }}>{feat.title}</div>
                      <div style={{ fontSize: 12, color: "var(--text-secondary)", marginTop: 2 }}>{feat.desc}</div>
                    </div>
                  </div>
                ))}
              </div>

            </div>
          </div>
        </div>
      </section>

      {/* ── FEATURES ── */}
      <section className="section" style={{ background: "var(--bg-secondary)" }}>
        <div className="container">
          <div className="fade-up">
            <div className="section-tag">Core Features</div>
            <h2 className="section-title">Everything you need<br />for health monitoring</h2>
            <p className="section-subtitle">From real-time vitals to AI-powered predictions, our system covers every aspect of patient health monitoring.</p>
          </div>
          <div className="features-grid">
            {FEATURES.map((f, i) => (
              <div key={f.title} className="card feature-card" style={{ animationDelay: `${i * 0.08}s` }}>
                <div className="feature-icon" style={{ background: f.bg }}>
                  <span>{f.icon}</span>
                </div>
                <div className="feature-title">{f.title}</div>
                <div className="feature-desc">{f.desc}</div>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* ── DEVICES ── */}
      <section className="section">
        <div className="container">
          <div className="fade-up">
            <div className="section-tag">Hardware</div>
            <h2 className="section-title">IoT Device Ecosystem</h2>
            <p className="section-subtitle">Medical-grade sensors working together on the ESP32 platform for comprehensive health monitoring.</p>
          </div>
          <div className="devices-grid" style={{ gridTemplateColumns: "repeat(3, 1fr)" }}>
            {DEVICES.map((d) => (
              <div key={d.name} className="card device-card" style={{ textAlign: "left", padding: "24px 22px" }}>
                {/* Header */}
                <div style={{ display: "flex", alignItems: "center", gap: 12, marginBottom: 14 }}>
                  <div style={{
                    width: 44, height: 44, borderRadius: 12, fontSize: 22, flexShrink: 0,
                    display: "flex", alignItems: "center", justifyContent: "center",
                    background: `${d.color}18`, border: `1px solid ${d.color}30`
                  }}>{d.icon}</div>
                  <div>
                    <div className="device-name" style={{ marginBottom: 2 }}>{d.name}</div>
                    <div style={{ fontSize: 12, color: d.color, fontWeight: 600 }}>Active</div>
                  </div>
                </div>
                {/* Description */}
                <div className="device-desc" style={{ marginBottom: 14, lineHeight: 1.5 }}>{d.desc}</div>
                {/* Bullet specs */}
                <ul style={{ listStyle: "none", padding: 0, margin: 0, display: "flex", flexDirection: "column", gap: 6 }}>
                  {d.bullets.map((b) => (
                    <li key={b} style={{ display: "flex", alignItems: "flex-start", gap: 7, fontSize: 12, color: "var(--text-secondary)" }}>
                      <span style={{ color: d.color, marginTop: 2, flexShrink: 0 }}>▸</span>
                      {b}
                    </li>
                  ))}
                </ul>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* ── CTA ── */}
      <section className="section" style={{ background: "var(--bg-secondary)", textAlign: "center" }}>
        <div className="container">
          <div style={{ maxWidth: 560, margin: "0 auto" }}>
            <div className="section-tag">Get Started</div>
            <h2 className="section-title">Start monitoring health today</h2>
            <p className="section-subtitle" style={{ margin: "0 auto 36px" }}>
              Connect your IoT device, link your ThingSpeak channel, and get real-time health insights in minutes.
            </p>
            <div style={{ display: "flex", gap: 14, justifyContent: "center", flexWrap: "wrap" }}>
              <Link href="/register" className="btn btn-primary" style={{ fontSize: "16px", padding: "14px 32px" }}>Create Account</Link>
              <Link href="/how-to-use" className="btn btn-secondary" style={{ fontSize: "16px", padding: "14px 32px" }}>Learn More</Link>
            </div>
          </div>
        </div>
      </section>

      <Footer />
    </>
  );
}

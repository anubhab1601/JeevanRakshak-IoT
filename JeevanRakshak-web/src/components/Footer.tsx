import React from "react";
import Link from "next/link";
import Image from "next/image";

export default function Footer() {
  return (
    <footer className="footer">
      <div className="container">
        <div className="footer-grid">
          <div>
            <div style={{ display: "flex", alignItems: "center", gap: 10, marginBottom: 8 }}>
              <Image src="/Logo.png?v=3" alt="JeevanRakshak Logo" width={32} height={32} unoptimized={true} style={{ borderRadius: 8, objectFit: "contain", background: "var(--bg-card)" }} />
              <span style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 17 }}>JeevanRakshak</span>
            </div>
            <p className="footer-desc">
              Real-time health monitoring powered by ESP32, MAX30102, DS18B20, MPU6050 and GPS with ThingSpeak cloud integration and AI-driven predictions.
            </p>
          </div>
          <div>
            <div className="footer-title">Navigation</div>
            <Link href="/" className="footer-link">Home</Link>
            <Link href="/dashboard" className="footer-link">Dashboard</Link>
            <Link href="/how-to-use" className="footer-link">How to Use</Link>
            <Link href="/profile" className="footer-link">Profile</Link>
          </div>
          <div>
            <div className="footer-title">Tech Stack</div>
            <span className="footer-link">ESP32 Microcontroller</span>
            <span className="footer-link">MAX30102 · DS18B20 · MPU6050</span>
            <span className="footer-link">ThingSpeak Cloud</span>
            <span className="footer-link">Firebase · Next.js</span>
          </div>
        </div>
        <div className="footer-bottom">
          <span className="footer-copy">© 2026 JeevanRakshak. All rights reserved.</span>
          <span className="footer-copy">Built for healthcare innovation.</span>
        </div>
      </div>
    </footer>
  );
}

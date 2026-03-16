"use client";
import React, { useState } from "react";
import Navbar from "@/components/Navbar";
import Footer from "@/components/Footer";
import Link from "next/link";
import toast from "react-hot-toast";

export default function HowToUsePage() {
  const [query, setQuery] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const handleQuerySubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!query.trim()) return;
    setSubmitting(true);
    // Simulate sending query
    setTimeout(() => {
      toast.success("Query submitted successfully! We will get back to you soon.");
      setQuery("");
      setSubmitting(false);
    }, 1000);
  };

  return (
    <>
      <Navbar />
      
      <div className="container" style={{ paddingTop: "120px", paddingBottom: "60px", maxWidth: "800px" }}>
        <h1 style={{ fontSize: "3rem", marginBottom: "20px", textAlign: "center" }}>How to Use <span className="gradient-text">JeevanRakshak</span></h1>
        <p style={{ fontSize: "1.1rem", color: "var(--text-secondary)", textAlign: "center", marginBottom: "60px" }}>
          Your complete guide to setting up and monitoring health vitals.
        </p>

        {/* ── Steps ── */}
        <section style={{ marginBottom: "60px" }}>
          <h2 style={{ fontSize: "2rem", marginBottom: "30px" }}>Quick Setup Guide</h2>
          
          <div style={{ display: "flex", flexDirection: "column", gap: "24px" }}>
            {[
              { step: 1, title: "Create an Account", desc: "Sign up using your email or Google account to access your central dashboard." },
              { step: 2, title: "Connect ThingSpeak", desc: "Log in and follow the Setup Wizard to link your IoT hardware using your ThingSpeak Channel ID." },
              { step: 3, title: "Add Emergency Contact", desc: "Configure a caregiver's email in your profile so they receive instant alerts if your vitals are critical." },
              { step: 4, title: "Power on ESP32", desc: "Ensure your ESP32 device is powered on, connected to WiFi, and actively reading sensor data from MAX30102, DS18B20 & MPU6050." },
              { step: 5, title: "Monitor Live", desc: "Go to the Dashboard to view your real-time heart rate, SpO2, blood pressure, temperature, and AI risk analysis." },
            ].map((s) => (
              <div key={s.step} className="card" style={{ padding: "24px", display: "flex", gap: "24px", alignItems: "flex-start" }}>
                <div style={{ 
                  width: "48px", height: "48px", borderRadius: "50%", background: "rgba(79,158,255,0.1)", 
                  color: "var(--accent)", fontSize: "20px", fontWeight: "bold", display: "flex", 
                  alignItems: "center", justifyContent: "center", flexShrink: 0 
                }}>
                  {s.step}
                </div>
                <div>
                  <h3 style={{ fontSize: "1.2rem", marginBottom: "8px" }}>{s.title}</h3>
                  <p style={{ color: "var(--text-secondary)", lineHeight: "1.6" }}>{s.desc}</p>
                </div>
              </div>
            ))}
          </div>
        </section>

        {/* ── FAQ ── */}
        <section style={{ marginBottom: "60px" }}>
          <h2 style={{ fontSize: "2rem", marginBottom: "30px" }}>Frequently Asked Questions</h2>
          <div style={{ display: "flex", flexDirection: "column", gap: "16px" }}>
            {[
              { q: "How does fall detection work?", a: "The MPU6050 sensor on the device constantly measures acceleration. If it detects a sudden drop followed by impact, our algorithm triggers a 'Critical Fall' alert." },
              { q: "Is the AI prediction a medical diagnosis?", a: "No. Our Advanced AI models provide a risk assessment and pattern recognition based on your vitals, but should always be verified by a medical professional." },
              { q: "Can I export my data for my doctor?", a: "Yes. Use the 'Email Report' button on your dashboard to securely email a PDF/CSV of your vitals timeline directly to your inbox." },
              { q: "What happens if I lose WiFi connection?", a: "The ESP32 will attempt to reconnect automatically. The dashboard will show the last known values until a live connection is re-established." },
            ].map((faq, i) => (
              <div key={i} className="card" style={{ padding: "24px" }}>
                <h3 style={{ fontSize: "1.1rem", marginBottom: "12px", color: "var(--text-primary)" }}>{faq.q}</h3>
                <p style={{ color: "var(--text-secondary)", lineHeight: "1.6" }}>{faq.a}</p>
              </div>
            ))}
          </div>
        </section>

        {/* ── Query Section ── */}
        <section className="card" style={{ padding: "40px", background: "linear-gradient(135deg, var(--bg-secondary), var(--bg-card))" }}>
          <h2 style={{ fontSize: "1.8rem", marginBottom: "16px" }}>Have more questions?</h2>
          <p style={{ color: "var(--text-secondary)", marginBottom: "30px" }}>Drop us your query below and our support team will get back to you.</p>
          
          <form onSubmit={handleQuerySubmit} style={{ display: "flex", flexDirection: "column", gap: "16px" }}>
            <textarea 
              className="form-input" 
              rows={4} 
              placeholder="Describe your issue or question here..." 
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              style={{ resize: "vertical" }}
              required
            />
            <button 
              type="submit" 
              className="btn btn-primary" 
              disabled={submitting}
              style={{ alignSelf: "flex-end", padding: "12px 32px" }}
            >
              {submitting ? "Sending..." : "Send Query"}
            </button>
          </form>
        </section>

        <div style={{ textAlign: "center", marginTop: "40px" }}>
          <Link href="/dashboard" className="btn btn-secondary">
            ← Back to Dashboard
          </Link>
        </div>
      </div>
      
      <Footer />
    </>
  );
}

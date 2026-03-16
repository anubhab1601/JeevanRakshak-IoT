"use client";
import React, { useState } from "react";
import Link from "next/link";
import Image from "next/image";
import { useAuth } from "@/context/AuthContext";
import toast from "react-hot-toast";

export default function ForgotPasswordPage() {
  const { resetPassword } = useAuth();
  const [email, setEmail] = useState("");
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!email) return;
    setError("");
    setLoading(true);
    try {
      await resetPassword(email);
      setSuccess(true);
      toast.success("Reset link sent!");
    } catch (err: unknown) {
      const msg = (err as { message?: string })?.message ?? "";
      if (msg.includes("user-not-found")) {
        setError("No account found with this email address.");
      } else if (msg.includes("invalid-email")) {
        setError("Please enter a valid email address.");
      } else {
        setError("Failed to send reset link. Please try again.");
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-split">
      {/* Visual Side */}
      <div className="auth-left">
        <Link href="/" className="auth-logo-overlay">
          <Image src="/Logo.png?v=3" alt="JeevanRakshak Logo" width={40} height={40} unoptimized={true} style={{ borderRadius: 10, objectFit: "contain", background: "var(--bg-card)" }} />
          <span>Jeevan<span style={{ color: "var(--accent-3)" }}>Rakshak</span></span>
        </Link>
        <div className="auth-left-content">
          <h1>Recover your account access.</h1>
          <p>We'll send you a secure link to reset your password and get back to your health dashboard.</p>
        </div>
        <div className="auth-pattern" />
      </div>

      {/* Form Side */}
      <div className="auth-right">
        <div className="auth-form-container fade-up">
          <div className="auth-logo-mobile">
            <Link href="/" className="navbar-logo" style={{ color: "var(--text-primary)" }}>
              <Image src="/Logo.png?v=3" alt="JeevanRakshak Logo" width={24} height={24} unoptimized={true} style={{ borderRadius: 6, objectFit: "contain", background: "var(--bg-card)" }} />
              <span>Jeevan<span style={{ color: "var(--accent)" }}>Rakshak</span></span>
            </Link>
          </div>

          <h2 className="auth-title">Reset password</h2>
          <p className="auth-subtitle">Enter your email to receive recovery instructions</p>

          {success ? (
            <div style={{
              background: "rgba(52,211,153,0.1)",
              border: "1px solid rgba(52,211,153,0.3)",
              padding: "20px",
              borderRadius: "12px",
              color: "var(--accent-success)",
              textAlign: "center"
            }}>
              <div style={{ fontSize: 28, marginBottom: 8 }}>✓</div>
              <h3 style={{ fontSize: 16, marginBottom: 4 }}>Check your inbox</h3>
              <p style={{ fontSize: 13, color: "var(--text-secondary)" }}>
                We've sent a password reset link to <strong>{email}</strong>.
              </p>
              <div style={{ marginTop: 24 }}>
                <Link href="/login" className="btn btn-primary" style={{ padding: "10px 20px" }}>
                  Return to Login
                </Link>
              </div>
            </div>
          ) : (
            <form className="auth-form" onSubmit={handleSubmit}>
              {error && <div className="error-msg">{error}</div>}
              
              <div className="form-group">
                <label className="form-label">Email address</label>
                <input className="form-input" type="email" placeholder="you@example.com"
                  value={email} onChange={(e) => setEmail(e.target.value)} required autoFocus />
              </div>

              <button type="submit" className="btn btn-primary" disabled={loading}
                style={{ width: "100%", justifyContent: "center", padding: "13px", fontSize: "15px", opacity: loading ? 0.7 : 1, marginTop: 8 }}>
                {loading ? "Sending link…" : "Send Reset Link"}
              </button>
            </form>
          )}

          {!success && (
            <div className="auth-footer">
              Remember your password?{" "}
              <Link href="/login">Sign in</Link>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

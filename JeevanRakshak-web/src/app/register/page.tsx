"use client";
import React, { useState } from "react";
import Link from "next/link";
import Image from "next/image";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import toast from "react-hot-toast";

const GoogleIcon = () => (
  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 48 48" width="20px" height="20px" style={{ display: "block" }}>
    <path fill="#FFC107" d="M43.611,20.083H42V20H24v8h11.303c-1.649,4.657-6.08,8-11.303,8c-6.627,0-12-5.373-12-12c0-6.627,5.373-12,12-12c3.059,0,5.842,1.154,7.961,3.039l5.657-5.657C34.046,6.053,29.268,4,24,4C12.955,4,4,12.955,4,24c0,11.045,8.955,20,20,20c11.045,0,20-8.955,20-20C44,22.659,43.862,21.35,43.611,20.083z"/>
    <path fill="#FF3D00" d="M6.306,14.691l6.571,4.819C14.655,15.108,18.961,12,24,12c3.059,0,5.842,1.154,7.961,3.039l5.657-5.657C34.046,6.053,29.268,4,24,4C16.318,4,9.656,8.337,6.306,14.691z"/>
    <path fill="#4CAF50" d="M24,44c5.166,0,9.86-1.977,13.409-5.192l-6.19-5.238C29.211,35.091,26.715,36,24,36c-5.202,0-9.619-3.317-11.283-7.946l-6.522,5.025C9.505,39.556,16.227,44,24,44z"/>
    <path fill="#1976D2" d="M43.611,20.083H42V20H24v8h11.303c-0.792,2.237-2.231,4.166-4.087,5.571c0.001-0.001,0.002-0.001,0.003-0.002l6.19,5.238C36.971,39.205,44,34,44,24C44,22.659,43.862,21.35,43.611,20.083z"/>
  </svg>
);

export default function RegisterPage() {
  const { register, loginWithGoogle } = useAuth();
  const router = useRouter();
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [loading, setLoading] = useState(false);
  const [googleLoading, setGoogleLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError("");
    if (password !== confirm) { setError("Passwords do not match."); return; }
    if (password.length < 6) { setError("Password must be at least 6 characters."); return; }
    setLoading(true);
    try {
      await register(email, password, name);
      toast.success("Account created! Welcome.");
      router.push("/dashboard");
    } catch (err: unknown) {
      const msg = (err as { message?: string })?.message ?? "";
      if (msg.includes("email-already-in-use")) setError("This email is already registered.");
      else if (msg.includes("invalid-email")) setError("Please enter a valid email address.");
      else setError("Registration failed. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const handleGoogle = async () => {
    setError("");
    setGoogleLoading(true);
    try {
      await loginWithGoogle();
      toast.success("Welcome!");
      router.push("/dashboard");
    } catch (err: unknown) {
      const msg = (err as { message?: string })?.message ?? "";
      if (msg.includes("popup-closed-by-user")) return; // silent
      setError("Google sign-in failed. Please try again.");
    } finally {
      setGoogleLoading(false);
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
          <h1>Start monitoring your health today.</h1>
          <p>Join us to link your ESP32 hardware, sync sensors, and receive predictive warnings in real-time.</p>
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

          <h2 className="auth-title">Create an account</h2>
          <p className="auth-subtitle">It&apos;s free and takes less than a minute</p>

          <form className="auth-form" onSubmit={handleSubmit}>
            {error && <div className="error-msg">{error}</div>}

            <button type="button" className="btn btn-secondary google-btn" onClick={handleGoogle} disabled={googleLoading || loading} style={{ width: "100%", justifyContent: "center", padding: "12px", fontSize: "15px", columnGap: "12px" }}>
              <GoogleIcon />
              {googleLoading ? "Connecting…" : "Sign up with Google"}
            </button>

            <div className="auth-divider">
              <span>or register with email</span>
            </div>

            <div className="form-group">
              <label className="form-label">Full name</label>
              <input className="form-input" type="text" placeholder="John Doe"
                value={name} onChange={(e) => setName(e.target.value)} required />
            </div>

            <div className="form-group">
              <label className="form-label">Email address</label>
              <input className="form-input" type="email" placeholder="you@example.com"
                value={email} onChange={(e) => setEmail(e.target.value)} required autoComplete="email" />
            </div>

            <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 14 }}>
              <div className="form-group">
                <label className="form-label">Password</label>
                <input className="form-input" type="password" placeholder="Min. 6 characters"
                  value={password} onChange={(e) => setPassword(e.target.value)} required />
              </div>
              <div className="form-group">
                <label className="form-label">Confirm password</label>
                <input className="form-input" type="password" placeholder="Repeat password"
                  value={confirm} onChange={(e) => setConfirm(e.target.value)} required />
              </div>
            </div>

            <button type="submit" className="btn btn-primary" disabled={loading || googleLoading}
              style={{ width: "100%", justifyContent: "center", padding: "13px", fontSize: "15px", opacity: loading ? 0.7 : 1, marginTop: 8 }}>
              {loading ? "Creating account…" : "Create Account"}
            </button>
          </form>

          <div className="auth-footer">
            Already have an account?{" "}
            <Link href="/login">Sign in</Link>
          </div>
        </div>
      </div>
    </div>
  );
}

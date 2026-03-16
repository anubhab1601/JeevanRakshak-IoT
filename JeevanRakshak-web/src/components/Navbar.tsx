"use client";
import React, { useState, useRef, useEffect } from "react";
import Link from "next/link";
import Image from "next/image";
import { usePathname, useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { useTheme } from "@/context/ThemeContext";
import toast from "react-hot-toast";

export default function Navbar() {
  const { user, logout } = useAuth();
  const { theme, toggle } = useTheme();
  const pathname = usePathname();
  const router = useRouter();
  const [open, setOpen] = useState(false);
  const dropRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const handler = (e: MouseEvent) => {
      if (dropRef.current && !dropRef.current.contains(e.target as Node)) setOpen(false);
    };
    document.addEventListener("mousedown", handler);
    return () => document.removeEventListener("mousedown", handler);
  }, []);

  const handleLogout = async () => {
    try { await logout(); toast.success("Logged out"); router.push("/"); }
    catch { toast.error("Failed to logout"); }
    setOpen(false);
  };

  const initials = user?.displayName
    ? user.displayName.split(" ").map((n) => n[0]).join("").slice(0, 2)
    : user?.email?.[0].toUpperCase() ?? "U";

  const navLinks = [
    { href: "/", label: "Home" },
    { href: "/dashboard", label: "Dashboard" },
    { href: "/how-to-use", label: "How to Use" },
  ];

  return (
    <nav className="navbar">
      <div className="container">
        {/* Logo */}
        <Link href="/" className="navbar-logo">
          <Image src="/Logo.png?v=3" alt="JeevanRakshak Logo" width={32} height={32} unoptimized={true} style={{ borderRadius: 8, objectFit: "contain", background: "var(--bg-card)" }} />
          <span>Jeevan<span style={{ color: "var(--accent)" }}>Rakshak</span></span>
        </Link>

        {/* Links */}
        <div className="navbar-links">
          {navLinks.map((l) => (
            <Link key={l.href} href={l.href}
              className={`navbar-link ${pathname === l.href ? "active" : ""}`}>
              {l.label}
            </Link>
          ))}
        </div>

        {/* Actions */}
        <div className="navbar-actions">
          {/* Theme toggle */}
          <button className="btn-icon" onClick={toggle} title="Toggle theme" aria-label="Toggle theme">
            {theme === "dark" ? "☀" : "◑"}
          </button>

          {user ? (
            <div className="dropdown" ref={dropRef}>
              <div className="avatar" onClick={() => setOpen((o) => !o)} title={user.email ?? ""}>
                {initials}
              </div>
              <div className={`dropdown-menu ${open ? "open" : ""}`}>
                <div className="dropdown-header">
                  <div className="dh-name">{user.displayName ?? "User"}</div>
                  <div className="dh-email">{user.email}</div>
                </div>
                <div className="dropdown-divider" />
                <Link href="/dashboard" className="dropdown-item" onClick={() => setOpen(false)}>
                  Dashboard
                </Link>
                <Link href="/profile" className="dropdown-item" onClick={() => setOpen(false)}>
                  Profile & Settings
                </Link>
                <div className="dropdown-divider" />
                <div className="dropdown-item" onClick={toggle}>
                  {theme === "dark" ? "Light Mode" : "Dark Mode"}
                </div>
                <div className="dropdown-divider" />
                <div className="dropdown-item" onClick={handleLogout}
                  style={{ color: "var(--accent-danger)" }}>
                  Sign Out
                </div>
              </div>
            </div>
          ) : (
            <>
              <Link href="/login" className="btn btn-secondary" style={{ padding: "8px 18px", fontSize: "14px" }}>Login</Link>
              <Link href="/register" className="btn btn-primary" style={{ padding: "8px 18px", fontSize: "14px" }}>Get Started</Link>
            </>
          )}
        </div>
      </div>
    </nav>
  );
}

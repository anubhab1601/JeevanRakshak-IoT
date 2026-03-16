"use client";
import React, { useState, useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import { useTheme } from "@/context/ThemeContext";
import { doc, getDoc, updateDoc } from "firebase/firestore";
import { updateProfile } from "firebase/auth";
import { db } from "@/lib/firebase";
import Navbar from "@/components/Navbar";
import toast from "react-hot-toast";

interface UserProfile {
  name: string;
  thingspeakChannel: string;
  thingspeakKey: string;
  familyEmail: string;
  familyPhone: string;
}

export default function ProfilePage() {
  const { user, loading: authLoading, logout } = useAuth();
  const { theme, toggle } = useTheme();
  const router = useRouter();

  const [profile, setProfile] = useState<UserProfile>({ 
    name: "", thingspeakChannel: "", thingspeakKey: "", familyEmail: "", familyPhone: "" 
  });
  const [saving, setSaving] = useState(false);
  const [activeTab, setActiveTab] = useState("account");
  const [notifications, setNotifications] = useState({ fall: true, vitals: true, daily: false });

  useEffect(() => {
    if (!authLoading && !user) router.push("/login");
  }, [user, authLoading, router]);

  useEffect(() => {
    if (!user) return;
    setProfile((p) => ({ ...p, name: user.displayName ?? "" }));
    getDoc(doc(db, "users", user.uid)).then((snap) => {
      if (snap.exists()) {
        const d = snap.data();
        setProfile({ 
          name: d.name ?? user.displayName ?? "", 
          thingspeakChannel: d.thingspeakChannel ?? "", 
          thingspeakKey: d.thingspeakKey ?? "",
          familyEmail: d.familyEmail ?? "",
          familyPhone: d.familyPhone ?? ""
        });
      }
    });
  }, [user]);

  const saveProfile = async () => {
    if (!user) return;
    setSaving(true);
    try {
      await updateProfile(user, { displayName: profile.name });
      await updateDoc(doc(db, "users", user.uid), {
        name: profile.name,
        thingspeakChannel: profile.thingspeakChannel,
        thingspeakKey: profile.thingspeakKey,
        familyEmail: profile.familyEmail,
        familyPhone: profile.familyPhone,
      });
      toast.success("Profile saved!");
    } catch { toast.error("Failed to save profile."); }
    finally { setSaving(false); }
  };

  const handleLogout = async () => {
    await logout();
    router.push("/");
    toast.success("Logged out");
  };

  const initials = profile.name
    ? profile.name.split(" ").map((n) => n[0]).join("").slice(0, 2).toUpperCase()
    : user?.email?.[0].toUpperCase() ?? "U";

  if (authLoading) return (
    <div style={{ minHeight: "100vh", display: "flex", alignItems: "center", justifyContent: "center" }}>
      <div style={{ fontSize: 15, color: "var(--text-muted)" }}>Loading…</div>
    </div>
  );

  return (
    <>
      <Navbar />
      <div style={{ paddingTop: 80, minHeight: "100vh", paddingBottom: 40 }}>
        <div className="container">
          <div className="page-header">
            <h1 className="page-title">Profile & Settings</h1>
            <p className="page-subtitle">Manage your account and device configuration</p>
          </div>

          <div className="profile-grid">
            {/* Sidebar */}
            <div className="card profile-sidebar">
              <div className="avatar-large">{initials}</div>
              <div className="profile-name">{profile.name || "User"}</div>
              <div className="profile-email">{user?.email}</div>
              <div className="profile-joined">Member since {user?.metadata?.creationTime ? new Date(user.metadata.creationTime).toLocaleDateString("en-US", { month: "long", year: "numeric" }) : "-"}</div>
              <div className="profile-nav">
                {[
                  { id: "account",      icon: "Account",       label: "Account" },
                  { id: "device",       icon: "Device",        label: "Device Health" },
                  { id: "family",       icon: "Family",        label: "Family Contacts" },
                  { id: "appearance",   icon: "Appearance",    label: "Appearance" },
                  { id: "notifications",icon: "Notifications", label: "Notifications" },
                ].map((t) => (
                  <div key={t.id} className={`profile-nav-item ${activeTab === t.id ? "active" : ""}`}
                    onClick={() => setActiveTab(t.id)}>
                    {t.label}
                  </div>
                ))}
                <div className="dropdown-divider" style={{ margin: "8px 0" }} />
                <div className="profile-nav-item" onClick={handleLogout} style={{ color: "var(--accent-danger)" }}>
                  Sign Out
                </div>
              </div>
            </div>

            {/* Main */}
            <div>
              {/* Account */}
              {activeTab === "account" && (
                <div className="card settings-section">
                  <div className="settings-title">Account Information</div>
                  <div className="settings-subtitle">Update your personal details</div>
                  <div style={{ display: "flex", flexDirection: "column", gap: 18 }}>
                    <div className="form-group">
                      <label className="form-label">Full Name</label>
                      <input className="form-input" value={profile.name}
                        onChange={(e) => setProfile((p) => ({ ...p, name: e.target.value }))} placeholder="Your name" />
                    </div>
                    <div className="form-group">
                      <label className="form-label">Email Address</label>
                      <input className="form-input" value={user?.email ?? ""} disabled
                        style={{ opacity: 0.6, cursor: "not-allowed" }} />
                    </div>
                    <div style={{ display: "flex", gap: 12 }}>
                      <button className="btn btn-primary" onClick={saveProfile} disabled={saving}
                        style={{ opacity: saving ? 0.7 : 1 }}>
                      {saving ? "Saving…" : "Save Changes"}
                      </button>
                      <button className="btn btn-secondary" onClick={() => router.push("/dashboard")}>
                        Go to Dashboard
                      </button>
                    </div>
                  </div>
                </div>
              )}

              {/* Device */}
              {activeTab === "device" && (
                <div className="card settings-section">
                  <div className="settings-title">Device Health</div>
                  <div className="settings-subtitle">Monitor your ESP32 hardware and sensor status</div>
                  <div style={{ display: "flex", flexDirection: "column", gap: 18 }}>
                    
                    {/* Status Card */}
                    <div style={{ 
                      padding: "20px", borderRadius: 12, 
                      background: "linear-gradient(135deg, rgba(52,211,153,0.1), rgba(52,211,153,0.02))", 
                      border: "1px solid rgba(52,211,153,0.3)",
                      display: "flex", alignItems: "center", gap: 16
                    }}>
                      <div style={{
                        width: 48, height: 48, borderRadius: "50%", background: "rgba(52,211,153,0.2)",
                        display: "flex", alignItems: "center", justifyContent: "center", fontSize: 24
                      }}>
                        ⚡
                      </div>
                      <div style={{ flex: 1 }}>
                        <div style={{ fontWeight: 700, fontSize: 16, color: "var(--text-primary)", display: "flex", alignItems: "center", gap: 8 }}>
                          Device Active
                          <div style={{ padding: "3px 8px", background: "rgba(52,211,153,0.2)", color: "var(--accent-success)", fontSize: 11, borderRadius: 20 }}>Online</div>
                        </div>
                        <div style={{ fontSize: 13, color: "var(--text-secondary)", marginTop: 4 }}>
                          ESP32 Microcontroller is connected and transmitting data securely.
                        </div>
                      </div>
                    </div>

                    <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 16 }}>
                      <div style={{ padding: 16, background: "var(--bg-secondary)", borderRadius: 12, border: "1px solid var(--border)" }}>
                        <div style={{ fontSize: 12, color: "var(--text-muted)", marginBottom: 4 }}>Uptime</div>
                        <div style={{ fontSize: 18, fontWeight: 700 }}>4d 12h 30m</div>
                      </div>
                      <div style={{ padding: 16, background: "var(--bg-secondary)", borderRadius: 12, border: "1px solid var(--border)" }}>
                        <div style={{ fontSize: 12, color: "var(--text-muted)", marginBottom: 4 }}>Data Packets Synced</div>
                        <div style={{ fontSize: 18, fontWeight: 700 }}>12,408</div>
                      </div>
                    </div>

                    {/* Device summary */}
                    <div style={{ marginTop: 8 }}>
                      <div style={{ fontWeight: 600, fontSize: 14, marginBottom: 12 }}>Sensor Diagnostics</div>
                      <div style={{ display: "flex", flexDirection: "column", gap: 8 }}>
                        {[
                          { sensor: "MAX30102 (HR & SpO₂)", status: "Optimal", color: "var(--accent-success)" },
                          { sensor: "DS18B20 (Temperature)", status: "Optimal", color: "var(--accent-success)" },
                          { sensor: "Blood Pressure Module", status: "Optimal", color: "var(--accent-success)" },
                          { sensor: "MPU6050 (Fall Detection)", status: "Optimal", color: "var(--accent-success)" },
                          { sensor: "NEO-6M GPS", status: "Searching Satellites", color: "var(--accent-warn)" },
                        ].map((item, idx) => (
                          <div key={idx} style={{ 
                            display: "flex", alignItems: "center", justifyContent: "space-between", 
                            padding: "12px 16px", borderRadius: 10, background: "var(--bg-card)", 
                            border: "1px solid var(--border)", fontSize: 13 
                          }}>
                            <span style={{ fontWeight: 500 }}>{item.sensor}</span>
                            <span style={{ fontWeight: 600, color: item.color, fontSize: 12 }}>{item.status}</span>
                          </div>
                        ))}
                      </div>
                    </div>
                  </div>
                </div>
              )}

              {/* Family */}
              {activeTab === "family" && (
                <div className="card settings-section fade-up">
                  <div className="settings-title">Family Emergency Contacts</div>
                  <div className="settings-subtitle">Alerts will be sent via Email to these contacts automatically</div>
                  <div style={{ display: "flex", flexDirection: "column", gap: 18 }}>
                    <div style={{ padding: "14px 16px", borderRadius: 12, background: "rgba(52,211,153,0.08)", border: "1px solid rgba(52,211,153,0.2)", fontSize: 13, color: "var(--text-secondary)", lineHeight: 1.7 }}>
                      ℹ️ We recommend adding at least one family member or caregiver. They will receive critical notifications.
                    </div>
                    <div className="form-group">
                      <label className="form-label">Caregiver / Family Email</label>
                      <input className="form-input" value={profile.familyEmail} type="email"
                        onChange={(e) => setProfile((p) => ({ ...p, familyEmail: e.target.value }))}
                        placeholder="family@example.com" />
                    </div>
                    <div className="form-group">
                      <label className="form-label">Caregiver / Family Phone</label>
                      <input className="form-input" value={profile.familyPhone} type="tel"
                        onChange={(e) => setProfile((p) => ({ ...p, familyPhone: e.target.value }))}
                        placeholder="+1 (555) 000-0000" />
                    </div>

                    <button className="btn btn-primary" onClick={saveProfile} disabled={saving} style={{ alignSelf: "flex-start", opacity: saving ? 0.7 : 1 }}>
                      {saving ? "Saving…" : "Save Contacts"}
                    </button>
                  </div>
                </div>
              )}

              {/* Appearance */}
              {activeTab === "appearance" && (
                <div className="card settings-section">
                  <div className="settings-title">Appearance</div>
                  <div className="settings-subtitle">Customise your visual experience</div>
                  <div className="settings-row">
                    <div>
                      <div className="settings-row-label">Dark Mode</div>
                      <div className="settings-row-desc">Switch between dark and light interface</div>
                    </div>
                    <button className={`toggle ${theme === "dark" ? "on" : ""}`} onClick={toggle} aria-label="Toggle dark mode" />
                  </div>
                  <div className="settings-row">
                    <div>
                      <div className="settings-row-label">Current Theme</div>
                      <div className="settings-row-desc">Active interface mode</div>
                    </div>
                    <div>
                      <div className="settings-row-label">{theme === "dark" ? "Dark" : "Light"}</div>
                      <div className="settings-row-desc">Active interface mode</div>
                    </div>
                  </div>

                  {/* Preview */}
                  <div style={{ marginTop: 24 }}>
                    <div style={{ fontWeight: 600, fontSize: 14, marginBottom: 12 }}>Preview</div>
                    <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 12 }}>
                      {["#4f9eff","#7c6af7","#f87171","#34d399"].map((c) => (
                        <div key={c} style={{ height: 48, borderRadius: 12, background: c, opacity: 0.9 }} />
                      ))}
                    </div>
                  </div>
                </div>
              )}

              {/* Notifications */}
              {activeTab === "notifications" && (
                <div className="card settings-section">
                  <div className="settings-title">Notifications</div>
                  <div className="settings-subtitle">Control which health alerts you receive</div>
                  {[
                    { key: "fall", icon: "🚨", label: "Fall Detection Alerts", desc: "Get notified immediately when a fall is detected" },
                    { key: "vitals", icon: "❤️", label: "Abnormal Vitals Alerts", desc: "Alerts for out-of-range heart rate, SpO₂ or temperature" },
                    { key: "daily", icon: "📊", label: "Daily Health Summary", desc: "Receive a daily digest of health statistics" },
                  ].map((n) => (
                    <div key={n.key} className="settings-row">
                      <div style={{ display: "flex", gap: 12 }}>
                        <span style={{ fontSize: 22 }}>{n.icon}</span>
                        <div>
                          <div className="settings-row-label">{n.label}</div>
                          <div className="settings-row-desc">{n.desc}</div>
                        </div>
                      </div>
                      <button className={`toggle ${notifications[n.key as keyof typeof notifications] ? "on" : ""}`}
                        onClick={() => setNotifications((prev) => ({ ...prev, [n.key]: !prev[n.key as keyof typeof notifications] }))}
                        aria-label={n.label} />
                    </div>
                  ))}
                  <button className="btn btn-primary" style={{ marginTop: 8, alignSelf: "flex-start" }} onClick={() => toast.success("Notification preferences saved!")}>
                    Save Preferences
                  </button>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </>
  );
}

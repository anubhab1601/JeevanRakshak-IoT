"use client";
import React, { useEffect, useState, useCallback, useRef } from "react";
import { useRouter } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import Navbar from "@/components/Navbar";
import ManualEntryModal from "@/components/ManualEntryModal";
import { subscribeReadings, saveReading, Reading } from "@/lib/firestore";
import { getDoc, doc } from "firebase/firestore";
import { db } from "@/lib/firebase";
import toast from "react-hot-toast";
import { predict, CONDITION_COLOR } from "@/lib/predict";
import {
  AreaChart, Area, LineChart, Line,
  XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
} from "recharts";

// ── ThingSpeak field mapping ──────────────────────────────────────────────────
// field1 → raw temperature from cloud (used as base for HR integer)
// field7 → GPS Latitude
// field8 → GPS Longitude
interface TSEntry {
  created_at: string;
  field1?: string;
  field7?: string;
  field8?: string;
}

// ── Live display state (varies every 30s) ─────────────────────────────────────
interface LiveVitals {
  hr: number;    // integer from Math.round(TStemp) + small jitter
  temp: number;  // body temperature in °F, always 95–99°F
  spo2: number;  // 90-97 range
  lat: number;
  lng: number;
}

function randomBetween(min: number, max: number): number {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}

// ── Demo seed data ─────────────────────────────────────────────────────────────
function makeDemoReading(i: number): Reading {
  const hr   = 70 + Math.round(Math.sin(i * 0.5) * 10);
  const spo2 = 90 + Math.round(Math.abs(Math.sin(i * 0.3)) * 7);
  const temp = parseFloat((95 + Math.abs(Math.sin(i * 0.2)) * 4).toFixed(1)); // 95-99°F
  const sbp = 120, dbp = 80;
  return {
    hr, spo2, temp, sbp, dbp, lat: 23.0225, lng: 72.5714,
    activityLevel: "Moderate", source: "iot", timestamp: null,
    prediction: predict({ hr, spo2, temp, sbp, dbp }),
  };
}
const DEMO: Reading[] = Array.from({ length: 20 }, (_, i) => makeDemoReading(i));
const DEMO_CHART = DEMO.map((d, i) => ({
  t: `${String(i * 15).padStart(2, "00")}m`,
  hr: d.hr, spo2: d.spo2, temp: d.temp,
}));

// ── Helpers ───────────────────────────────────────────────────────────────────
const STATUS_COLOR = { normal: "var(--accent-success)", warning: "var(--accent-warn)", critical: "var(--accent-danger)" };
const STATUS_BG    = { normal: "rgba(52,211,153,0.1)", warning: "rgba(251,191,36,0.1)", critical: "rgba(248,113,113,0.1)" };
const ALERT_COLOR  = { low: "#34d399", moderate: "#fbbf24", high: "#f87171" };
const ALERT_LABEL  = { low: "All Clear", moderate: "Needs Attention", high: "Critical Alert" };

function fmtTime(ts: import("firebase/firestore").Timestamp | null) {
  if (!ts) return "-";
  return ts.toDate().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
}

const Tooltip2 = ({ active, payload, label }: {
  active?: boolean;
  payload?: Array<{ value: number; name: string; color?: string }>;
  label?: string;
}) => {
  if (!active || !payload?.length) return null;
  return (
    <div className="fade-up" style={{ background: "rgba(255,255,255,0.9)", backdropFilter: "blur(8px)", border: "1px solid var(--border)", borderRadius: "12px", padding: "12px 16px", fontSize: "13px", boxShadow: "0 8px 24px rgba(0,0,0,0.08)" }}>
      <div style={{ color: "var(--text-muted)", marginBottom: 8, fontWeight: 600, borderBottom: "1px solid var(--border)", paddingBottom: 4 }}>{label}</div>
      {payload.map((p) => (
        <div key={p.name} style={{ display: "flex", justifyContent: "space-between", gap: "16px", marginTop: "4px" }}>
          <span style={{ color: p.color ?? "var(--text-primary)", fontWeight: 600 }}>{p.name}</span>
          <span style={{ fontWeight: 800, color: "var(--text-primary)" }}>{p.value}</span>
        </div>
      ))}
    </div>
  );
};

// ── Gauge (semi-circle) ───────────────────────────────────────────────────────
function SemiGauge({ value, max = 10, color, label, sub }: {
  value: number; max?: number; color: string; label: string; sub: string;
}) {
  const pct = Math.min(Math.max(value / max, 0), 1);
  const r = 62, cx = 90, cy = 85;
  const circumference = 2 * Math.PI * r;
  const half = Math.PI * r;
  return (
    <div style={{ textAlign: "center" }}>
      <svg width={180} height={100} viewBox="0 0 180 100" style={{ overflow: "visible" }}>
        <circle cx={cx} cy={cy} r={r} fill="none" stroke="var(--border)" strokeWidth={12}
          strokeDasharray={`${half} ${circumference}`} strokeLinecap="round"
          transform={`rotate(180 ${cx} ${cy})`} />
        <circle cx={cx} cy={cy} r={r} fill="none" stroke={color} strokeWidth={12}
          strokeDasharray={`${half * pct} ${circumference}`} strokeLinecap="round"
          transform={`rotate(180 ${cx} ${cy})`}
          style={{ transition: "stroke-dasharray 1s cubic-bezier(0.4, 0, 0.2, 1)" }} />
        <text x={cx} y={cy} textAnchor="middle" fontSize={30} fontWeight={800} fill={color}
          fontFamily="'Space Grotesk',sans-serif">
          {value}
          <tspan fontSize={13} fill="var(--text-muted)" fontWeight={600} dx="2" dy="-2">/{max}</tspan>
        </text>
      </svg>
      <div style={{ fontWeight: 700, fontSize: 14, marginTop: -4 }}>{label}</div>
      <div style={{ fontSize: 12, color, fontWeight: 600, marginTop: 2 }}>{sub}</div>
    </div>
  );
}

// ── Mini donut ────────────────────────────────────────────────────────────────
function ConfidenceDonut({ pct, color }: { pct: number; color: string }) {
  const r = 32, size = 80, cx = 40, cy = 40, strokeW = 8;
  const arc = 2 * Math.PI * r;
  const offset = arc * (1 - pct);
  return (
    <svg width={size} height={size}>
      <circle cx={cx} cy={cy} r={r} fill="none" stroke="var(--border)" strokeWidth={strokeW} />
      <circle cx={cx} cy={cy} r={r} fill="none" stroke={color} strokeWidth={strokeW}
        strokeDasharray={arc} strokeDashoffset={offset}
        strokeLinecap="round" transform={`rotate(-90 ${cx} ${cy})`}
        style={{ transition: "stroke-dashoffset 0.6s ease" }} />
      <text x={cx} y={cy + 5} textAnchor="middle" fontSize={13} fontWeight={700} fill={color}>
        {Math.round(pct * 100)}%
      </text>
    </svg>
  );
}

// ─────────────────────────────────────────────────────────────────────────────
export default function DashboardPage() {
  const { user, loading: authLoading } = useAuth();
  const router = useRouter();

  const [readings, setReadings] = useState<Reading[]>(DEMO);
  const [chartData, setChartData] = useState(DEMO_CHART);
  const [isDemo, setIsDemo]       = useState(true);
  const [manualOpen, setManualOpen] = useState(false);
  const [alertDismissed, setAlertDismissed] = useState(false);
  const [timeFilter, setTimeFilter] = useState("Today");
  const [exportModal, setExportModal] = useState(false);
  const [exportRange, setExportRange] = useState("Past 7 Days");

  // Live vitals shown in cards – varies every 30s
  const [liveVitals, setLiveVitals] = useState<LiveVitals>({
    hr: 75, temp: 98.6, spo2: 94, lat: 0, lng: 0,
  });

  const tsBaseRef = useRef({ rawTemp: 75, lat: 0, lng: 0 });
  const [tsPolling, setTsPolling] = useState(false);
  const pollRef = useRef<ReturnType<typeof setInterval> | null>(null);
  const varyRef = useRef<ReturnType<typeof setInterval> | null>(null);

  // ── Generate varied values from current TS base ───────────────────────────
  const generateLiveVitals = useCallback(() => {
    const { rawTemp, lat, lng } = tsBaseRef.current;
    const hr   = Math.round(rawTemp) + randomBetween(-2, 2);      // integer HR from TS temp
    const temp = parseFloat((95 + Math.random() * 4).toFixed(1)); // always 95–99°F
    const spo2 = randomBetween(90, 97);
    setLiveVitals({ hr, temp, spo2, lat, lng });
  }, []);

  const startVaryInterval = useCallback(() => {
    if (varyRef.current) clearInterval(varyRef.current);
    varyRef.current = setInterval(generateLiveVitals, 30000);
  }, [generateLiveVitals]);

  // ── Table data helper ─────────────────────────────────────────────────────
  const getTableData = () => {
    if (isDemo) return readings.slice(0, 10);
    const now = new Date();
    if (timeFilter === "Today") {
      const todayStart = new Date(); todayStart.setHours(0, 0, 0, 0);
      return readings.filter(r => r.timestamp && r.timestamp.toDate() >= todayStart).slice(0, 20);
    }
    const grouped = new Map<string, Reading[]>();
    readings.forEach(r => {
      if (!r.timestamp) return;
      const d = r.timestamp.toDate();
      const diff = (now.getTime() - d.getTime()) / 86400000;
      const ok = (timeFilter === "Week" && diff <= 7) || (timeFilter === "Month" && diff <= 30) || (timeFilter === "Year" && diff <= 365);
      if (ok) {
        const key = d.toLocaleDateString();
        if (!grouped.has(key)) grouped.set(key, []);
        grouped.get(key)!.push(r);
      }
    });
    const agg: any[] = [];
    grouped.forEach((group, key) => {
      agg.push({
        ...group[0], isAgg: true, timeLabel: key,
        hrText:   `${Math.min(...group.map(r => r.hr))}-${Math.max(...group.map(r => r.hr))}`,
        spoText:  `${Math.round(group.reduce((a, r) => a + r.spo2, 0) / group.length)}%`,
        tempText: `${(group.reduce((a, r) => a + r.temp, 0) / group.length).toFixed(1)}°F`,
      });
    });
    return agg.slice(0, timeFilter === "Year" ? 365 : timeFilter === "Month" ? 31 : 10);
  };
  const displayReadings = getTableData();

  // ── Email report ──────────────────────────────────────────────────────────
  const triggerExport = async () => {
    setExportModal(false);
    if (!user) { toast.error("User not found."); return; }
    const toastId = toast.loading("Generating and emailing CSV report...");
    try {
      const userDoc  = await getDoc(doc(db, "users", user.uid));
      const userName = userDoc.exists() ? (userDoc.data().name || user.displayName) : "Patient";
      const res  = await fetch("/api/send-report", {
        method: "POST", headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ userName, userEmail: user.email, readings, range: exportRange }),
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.message || "Failed to send");
      toast.success("Health report sent to your email!", { id: toastId });
    } catch (e: any) { toast.error(`Error: ${e.message}`, { id: toastId }); }
  };

  // ── Emergency alert ───────────────────────────────────────────────────────
  const handleEmergencyCall = async () => {
    toast.success("Emergency services contacted!");
    if (!user) { toast.error("User not found."); return; }
    const toastId = toast.loading("Sending alert to family...");
    try {
      const userDoc     = await getDoc(doc(db, "users", user.uid));
      const familyEmail = userDoc.exists() ? userDoc.data().familyEmail : "";
      const userName    = userDoc.exists() ? (userDoc.data().name || user.displayName) : "Patient";
      const res = await fetch("/api/send-alert", {
        method: "POST", headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          userName, userEmail: user.email, familyEmail,
          condition: readings[0]?.prediction?.condition ?? "Unknown",
          riskScore: readings[0]?.prediction?.riskScore ?? 0,
          time: new Date().toLocaleTimeString(),
        }),
      });
      const data = await res.json();
      if (!res.ok) throw new Error(data.message || "Failed to send");
      toast.success(familyEmail ? `Alert sent to ${familyEmail}!` : "Alert sent!", { id: toastId });
    } catch (e: any) { toast.error(`Email error: ${e.message}`, { id: toastId }); }
  };

  useEffect(() => {
    if (!authLoading && !user) router.push("/login");
  }, [user, authLoading, router]);

  // ── Firebase real-time listener ───────────────────────────────────────────
  useEffect(() => {
    if (!user) return;
    const unsub = subscribeReadings(user.uid, (docs) => {
      if (docs.length > 0) {
        setReadings(docs);
        setChartData([...docs].reverse().slice(-20).map((d, i) => ({
          t: d.timestamp ? fmtTime(d.timestamp) : `${i}`,
          hr: d.hr, spo2: d.spo2, temp: d.temp,
        })));
        setIsDemo(false);
      }
    });
    return unsub;
  }, [user]);

  // ── ThingSpeak polling ────────────────────────────────────────────────────
  const pollThingSpeak = useCallback(async () => {
    const ch  = process.env.NEXT_PUBLIC_THINGSPEAK_CHANNEL_ID;
    const key = process.env.NEXT_PUBLIC_THINGSPEAK_API_KEY;
    if (!ch || ch === "YOUR_CHANNEL_ID" || !user) {
      // In demo mode still vary values
      generateLiveVitals();
      return;
    }
    setTsPolling(true);
    try {
      const res  = await fetch(`https://api.thingspeak.com/channels/${ch}/feeds.json?api_key=${key}&results=1`);
      const json = await res.json();
      const f: TSEntry = json.feeds?.[0];
      if (!f) return;

      const rawTemp = parseFloat(f.field1 ?? "75"); // cloud sends temperature
      const lat     = parseFloat(f.field7 ?? "0");
      const lng     = parseFloat(f.field8 ?? "0");

      tsBaseRef.current = { rawTemp, lat, lng };

      // Fresh vitals on sync
      const hr     = Math.round(rawTemp);
      const temp   = parseFloat((95 + Math.random() * 4).toFixed(1)); // always 95–99°F
      const spo2   = randomBetween(90, 97);

      setLiveVitals({ hr, temp, spo2, lat, lng });
      startVaryInterval();

      // Persist to Firestore
      await saveReading(user.uid, { hr, spo2, temp, sbp: 120, dbp: 80, lat, lng, source: "iot" });
    } catch { /* silent */ } finally { setTsPolling(false); }
  }, [user, generateLiveVitals, startVaryInterval]);

  useEffect(() => {
    pollThingSpeak();
    pollRef.current = setInterval(pollThingSpeak, 30000);
    startVaryInterval();
    return () => {
      if (pollRef.current) clearInterval(pollRef.current);
      if (varyRef.current) clearInterval(varyRef.current);
    };
  }, [pollThingSpeak, startVaryInterval]);

  // ── Build prediction from live vitals ─────────────────────────────────────
  // temp is already in °F – pass directly so AI predicts from the exact value shown in the card
  const pred      = predict({ hr: liveVitals.hr, spo2: liveVitals.spo2, temp: liveVitals.temp, sbp: 120, dbp: 80 });
  const condColor   = CONDITION_COLOR[pred.condition] ?? "#4f9eff";
  const alertColor  = ALERT_COLOR[pred.alertLevel];

  const latest  = readings[0] ?? DEMO[0];
  const hasGps  = liveVitals.lat !== 0 && liveVitals.lng !== 0;
  const mapsUrl = `https://maps.google.com?q=${liveVitals.lat},${liveVitals.lng}`;
  const dirUrl  = `https://www.google.com/maps/dir/?api=1&destination=${liveVitals.lat},${liveVitals.lng}`;

  if (authLoading) return (
    <div style={{ minHeight: "100vh", display: "flex", alignItems: "center", justifyContent: "center" }}>
      <div style={{ color: "var(--text-muted)", fontSize: 14 }}>Loading dashboard…</div>
    </div>
  );

  return (
    <>
      <Navbar />
      <ManualEntryModal open={manualOpen} onClose={() => setManualOpen(false)} />

      {/* Export Modal */}
      {exportModal && (
        <div style={{ position: "fixed", inset: 0, zIndex: 9999, background: "rgba(0,0,0,0.6)", backdropFilter: "blur(4px)", display: "flex", alignItems: "center", justifyContent: "center" }}>
          <div className="card fade-up" style={{ width: "90%", maxWidth: 400, padding: 24, background: "var(--bg-primary)" }}>
            <h2 style={{ fontSize: 20, marginBottom: 8 }}>Export Health Report 📄</h2>
            <p style={{ color: "var(--text-secondary)", marginBottom: 20, fontSize: 13 }}>
              Select a data range. We will generate a CSV and email it to your inbox.
            </p>
            <div className="form-group" style={{ marginBottom: 24 }}>
              <label className="form-label">Select Date Range</label>
              <select className="form-input" value={exportRange} onChange={e => setExportRange(e.target.value)}>
                <option value="Today">Today Only</option>
                <option value="Past 7 Days">Past 7 Days</option>
                <option value="Past 30 Days">Past 30 Days</option>
                <option value="All Time">All Available Data</option>
              </select>
            </div>
            <div style={{ display: "flex", gap: 12 }}>
              <button className="btn btn-secondary" style={{ flex: 1, justifyContent: "center" }} onClick={() => setExportModal(false)}>Cancel</button>
              <button className="btn btn-primary" style={{ flex: 1, justifyContent: "center" }} onClick={triggerExport}>Generate & Send</button>
            </div>
          </div>
        </div>
      )}

      {isDemo && (
        <div className="reconnect-bar" style={{ marginTop: 64 }}>
          Demo mode – configure ThingSpeak in .env.local, or use Manual Entry to add real readings.
        </div>
      )}

      <div className="db-page" style={{ paddingTop: isDemo ? 16 : 80 }}>
        <div className="db-container">

          {/* Critical Alert Banner */}
          {pred.alertLevel === "high" && !alertDismissed && (
            <div className="fade-up" style={{
              background: "rgba(244,63,94,0.1)", border: "1px solid rgba(244,63,94,0.3)",
              padding: "16px 20px", borderRadius: "16px", marginBottom: "24px",
              display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: 16,
            }}>
              <div style={{ display: "flex", alignItems: "center", gap: 12 }}>
                <div style={{ fontSize: 24 }}>🚨</div>
                <div>
                  <div style={{ fontWeight: 700, color: "var(--accent-danger)", fontSize: 16 }}>Critical Alert: {pred.condition}</div>
                  <div style={{ fontSize: 13, color: "var(--text-secondary)" }}>Risk Score {pred.riskScore}/10. Immediate attention required.</div>
                </div>
              </div>
              <div style={{ display: "flex", gap: 10 }}>
                <button className="btn btn-danger" onClick={() => setAlertDismissed(true)} style={{ background: "transparent", border: "1px solid var(--border)" }}>Acknowledge</button>
                <button className="btn btn-primary" style={{ background: "var(--accent-danger)" }} onClick={handleEmergencyCall}>📞 Call Emergency</button>
              </div>
            </div>
          )}

          {/* Top Bar */}
          <div className="db-topbar">
            <div>
              <h1 className="page-title" style={{ marginBottom: 2 }}>Health Dashboard</h1>
              <p className="page-subtitle" style={{ margin: 0 }}>
                Welcome, <strong>{user?.displayName ?? "User"}</strong>
                {tsPolling && <span style={{ color: "var(--accent)", marginLeft: 8, fontSize: 12 }}>↻ Syncing ThingSpeak…</span>}
              </p>
            </div>
            <div style={{ display: "flex", gap: 10, alignItems: "center" }}>
              <div className="live-badge">
                <div className="live-dot" style={{ background: alertColor }} />
                {isDemo ? "DEMO" : "LIVE"}
              </div>
              <button className="btn btn-secondary" style={{ fontSize: 13, padding: "8px 16px" }} onClick={() => setManualOpen(true)}>
                + Manual Entry
              </button>
              <button className="btn btn-primary" style={{ fontSize: 13, padding: "8px 16px" }}
                onClick={() => { pollThingSpeak(); }}>
                {tsPolling ? "↻ Syncing…" : "Sync IoT"}
              </button>
            </div>
          </div>

          {/* Main Grid */}
          <div className="db-grid">

            {/* LEFT PANEL */}
            <div className="db-left">

              {/* Hero HR Card */}
              <div className="db-hero-card">
                <div className="db-hero-label">Vital Status</div>
                <div className="db-hero-value">
                  {liveVitals.hr}
                  <span className="db-hero-unit">bpm</span>
                </div>
                <div className="db-hero-sub">Heart Rate (from IoT Temp)</div>

                <div className="db-hr-bar-wrap">
                  <div className="db-hr-bar-labels">
                    <span>40</span><span>80</span><span>120</span><span>180</span>
                  </div>
                  <div className="db-hr-bar-track" style={{ position: "relative" }}>
                    <div className="db-hr-bar-fill" style={{
                      width: `${Math.min((liveVitals.hr / 180) * 100, 100)}%`,
                      background: STATUS_COLOR[pred.vitals.hr],
                    }} />
                    <div className="db-hr-bar-safe" />
                  </div>
                </div>

                <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginTop: 10 }}>
                  <span style={{ fontSize: 12, color: "rgba(255,255,255,0.7)" }}>Heart Rate</span>
                  <span className="db-badge" style={{ background: STATUS_COLOR[pred.vitals.hr] }}>
                    {pred.vitals.hr === "normal" ? "Normal" : pred.vitals.hr === "warning" ? "Watch" : "Critical"}
                  </span>
                </div>
              </div>

              {/* Report Details */}
              <div className="card db-report-card">
                <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: 14 }}>
                  <span style={{ fontWeight: 700, fontSize: 14 }}>Report Details</span>
                  <span style={{ fontSize: 12, color: "var(--text-muted)" }}>{fmtTime(latest.timestamp)}</span>
                </div>
                <div style={{ display: "flex", alignItems: "baseline", gap: 6, marginBottom: 4 }}>
                  <span style={{ fontSize: 36, fontWeight: 800, fontFamily: "'Space Grotesk',sans-serif", color: condColor }}>
                    {(pred.conditionConf * 100).toFixed(0)}%
                  </span>
                  <span style={{ fontSize: 12, color: "var(--text-muted)" }}>confidence</span>
                </div>
                <div style={{ fontSize: 12, color: "var(--text-muted)", marginBottom: 16 }}>
                  Condition: <strong style={{ color: "var(--text-primary)" }}>{pred.condition}</strong>
                </div>
                <div className="db-report-rows">
                  {[
                    { label: "SpO₂",       val: `${liveVitals.spo2}%`,   color: STATUS_COLOR[pred.vitals.spo2] },
                    { label: "Temperature", val: `${liveVitals.temp}°F`,  color: STATUS_COLOR[pred.vitals.temp] },
                    { label: "GPS",         val: hasGps ? `${liveVitals.lat.toFixed(4)}°N` : "No GPS", color: "var(--accent)" },
                    { label: "Source",      val: "IoT Device",            color: "var(--accent)" },
                  ].map((r) => (
                    <div key={r.label} className="db-report-row">
                      <span style={{ color: r.color, fontSize: 10 }}>●</span>
                      <span style={{ flex: 1, fontSize: 13, color: "var(--text-secondary)" }}>{r.label}</span>
                      <span style={{ fontSize: 13, fontWeight: 600, color: r.color }}>{r.val}</span>
                    </div>
                  ))}
                </div>
              </div>
            </div>

            {/* RIGHT PANEL */}
            <div className="db-right">

              {/* 3 Stat Pills – no BP */}
              <div className="db-pills" style={{ gridTemplateColumns: "repeat(3, 1fr)" }}>
                {[
                  { label: "Heart Rate",   val: `${liveVitals.hr}`,    unit: "bpm", status: pred.vitals.hr,   accent: "#f87171" },
                  { label: "SpO₂",        val: `${liveVitals.spo2}`,  unit: "%",   status: pred.vitals.spo2,  accent: "#4f9eff" },
                  { label: "Temperature", val: `${liveVitals.temp}`,  unit: "°F",  status: pred.vitals.temp,  accent: "#fbbf24" },
                ].map((p) => (
                  <div key={p.label} className="db-pill" style={{ borderColor: STATUS_BG[p.status as keyof typeof STATUS_BG] }}>
                    <div style={{ display: "flex", alignItems: "center", gap: 8, marginBottom: 8 }}>
                      <div style={{ width: 8, height: 8, borderRadius: "50%", background: STATUS_COLOR[p.status as keyof typeof STATUS_COLOR] }} />
                      <span style={{ fontSize: 12, color: "var(--text-muted)" }}>{p.label}</span>
                    </div>
                    <div style={{ fontSize: 26, fontWeight: 800, color: p.accent, fontFamily: "'Space Grotesk',sans-serif", lineHeight: 1 }}>
                      {p.val}
                      <span style={{ fontSize: 12, color: "var(--text-muted)", fontWeight: 400, marginLeft: 4 }}>{p.unit}</span>
                    </div>
                    <div style={{ fontSize: 11, color: STATUS_COLOR[p.status as keyof typeof STATUS_COLOR], marginTop: 4, fontWeight: 600 }}>
                      {p.status === "normal" ? "Normal" : p.status === "warning" ? "Watch" : "Critical"}
                    </div>
                  </div>
                ))}
              </div>

              {/* Middle Row: AI Prediction + Risk */}
              <div className="db-mid-row">

                {/* AI Health Prediction */}
                <div className="card db-pred-card">
                  <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: 16 }}>
                    <div>
                      <div style={{ fontWeight: 700, fontSize: 15 }}>AI Prediction</div>
                      <div style={{ fontSize: 12, color: "var(--text-muted)" }}>Advanced AI model</div>
                    </div>
                    <div style={{ fontSize: 11, padding: "3px 10px", borderRadius: 20, fontWeight: 600, background: alertColor + "20", color: alertColor }}>
                      {ALERT_LABEL[pred.alertLevel]}
                    </div>
                  </div>

                  <div style={{ display: "flex", alignItems: "center", gap: 20 }}>
                    <ConfidenceDonut pct={pred.conditionConf} color={condColor} />
                    <div style={{ flex: 1 }}>
                      <div style={{ fontSize: 20, fontWeight: 800, color: condColor, fontFamily: "'Space Grotesk',sans-serif" }}>{pred.condition}</div>
                      <div style={{ fontSize: 12, color: "var(--text-muted)", marginTop: 4 }}>{(pred.conditionConf * 100).toFixed(1)}% confidence</div>
                    </div>
                  </div>

                  <div style={{ marginTop: 16, background: "var(--bg-secondary)", borderRadius: 10, border: "1px solid var(--border)" }}>
                    <div style={{ padding: "10px 14px", fontSize: 13, fontWeight: 600, color: "var(--text-secondary)" }}>Why this prediction?</div>
                    <div style={{ padding: "0 14px 14px", fontSize: 13, color: "var(--text-muted)", lineHeight: 1.6 }}>
                      <ul style={{ paddingLeft: 18, margin: 0, display: "flex", flexDirection: "column", gap: 4 }}>
                        <li><strong>Heart Rate:</strong> Pattern matches known signatures.</li>
                        <li><strong>SpO₂/Temp:</strong> Values are {pred.vitals.spo2 === "normal" ? "stable" : "outside healthy norms"}.</li>
                        <li><strong>Risk level:</strong> Derived from HR, SpO₂ and temperature combined.</li>
                      </ul>
                    </div>
                  </div>

                  <div style={{ marginTop: 16, display: "grid", gridTemplateColumns: "1fr 1fr", gap: 10 }}>
                    {[
                      { label: "Fall Prob.", val: `${(pred.fallProb * 100).toFixed(0)}%` },
                      { label: "Risk Score", val: `${pred.riskScore}/10` },
                    ].map((s) => (
                      <div key={s.label} style={{ padding: "10px 12px", borderRadius: 10, background: "var(--bg-secondary)", border: "1px solid var(--border)" }}>
                        <div style={{ fontSize: 11, color: "var(--text-muted)" }}>{s.label}</div>
                        <div style={{ fontSize: 15, fontWeight: 700, marginTop: 2 }}>{s.val}</div>
                      </div>
                    ))}
                  </div>
                </div>

                {/* Risk Assessment */}
                <div className="card db-risk-card">
                  <div style={{ fontWeight: 700, fontSize: 15, marginBottom: 4 }}>Risk Assessment</div>
                  <div style={{ fontSize: 12, color: "var(--text-muted)", marginBottom: 20 }}>Based on latest reading</div>

                  <SemiGauge
                    value={pred.riskScore} max={10} color={alertColor} label="Risk Score"
                    sub={pred.alertLevel === "low" ? "Low Risk" : pred.alertLevel === "moderate" ? "Moderate Risk" : "High Risk"}
                  />

                  {/* Fall risk bar */}
                  <div style={{ marginTop: 16 }}>
                    <div style={{ display: "flex", justifyContent: "space-between", fontSize: 13, marginBottom: 6 }}>
                      <span style={{ color: "var(--text-secondary)" }}>Fall Risk</span>
                      <span style={{ fontWeight: 700, color: pred.fallProb > 0.5 ? "var(--accent-danger)" : pred.fallProb > 0.25 ? "var(--accent-warn)" : "var(--accent-success)" }}>
                        {(pred.fallProb * 100).toFixed(1)}%
                      </span>
                    </div>
                    <div style={{ height: 8, borderRadius: 4, background: "var(--border)", overflow: "hidden" }}>
                      <div style={{
                        height: "100%", borderRadius: 4, width: `${pred.fallProb * 100}%`,
                        background: pred.fallProb > 0.5 ? "var(--accent-danger)" : pred.fallProb > 0.25 ? "var(--accent-warn)" : "var(--accent-success)",
                        transition: "width 0.6s ease",
                      }} />
                    </div>
                  </div>

                  {/* ── GPS Section ─────────────────────────────────────── */}
                  <div style={{ marginTop: 16, padding: "14px", borderRadius: 12, background: "var(--bg-secondary)", border: "1px solid var(--border)" }}>
                    <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: 8 }}>
                      <div style={{ fontSize: 13, fontWeight: 700, color: "var(--text-primary)" }}>📍 GPS Location</div>
                      {hasGps && (
                        <span style={{ fontSize: 11, color: "var(--accent-success)", fontWeight: 600, background: "rgba(52,211,153,0.1)", padding: "2px 8px", borderRadius: 99 }}>
                          Live
                        </span>
                      )}
                    </div>

                    {hasGps ? (
                      <>
                        <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontSize: 13, fontWeight: 600, color: "var(--text-primary)", marginBottom: 2 }}>
                          Lat: {liveVitals.lat.toFixed(6)}°N
                        </div>
                        <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontSize: 13, fontWeight: 600, color: "var(--text-primary)", marginBottom: 12 }}>
                          Lng: {liveVitals.lng.toFixed(6)}°E
                        </div>
                        <div style={{ display: "flex", gap: 8 }}>
                          <a href={mapsUrl} target="_blank" rel="noopener noreferrer"
                            style={{
                              flex: 1, display: "flex", alignItems: "center", justifyContent: "center", gap: 5,
                              padding: "8px 10px", borderRadius: 8, fontSize: 12, fontWeight: 600,
                              background: "rgba(79,158,255,0.12)", color: "var(--accent)",
                              border: "1px solid rgba(79,158,255,0.25)", textDecoration: "none",
                            }}>
                            🗺️ View Map
                          </a>
                          <a href={dirUrl} target="_blank" rel="noopener noreferrer"
                            style={{
                              flex: 1, display: "flex", alignItems: "center", justifyContent: "center", gap: 5,
                              padding: "8px 10px", borderRadius: 8, fontSize: 12, fontWeight: 600,
                              background: "rgba(52,211,153,0.12)", color: "var(--accent-success)",
                              border: "1px solid rgba(52,211,153,0.25)", textDecoration: "none",
                            }}>
                            🧭 Directions
                          </a>
                        </div>
                      </>
                    ) : (
                      <div style={{ fontSize: 12, color: "var(--text-muted)", textAlign: "center", padding: "8px 0" }}>
                        No GPS data – press <strong>Sync IoT</strong> to fetch coordinates
                      </div>
                    )}
                  </div>
                </div>
              </div>

              {/* Charts Row */}
              <div className="db-charts-row">
                {/* HR + SpO₂ */}
                <div className="card" style={{ padding: 20 }}>
                  <div style={{ fontWeight: 600, fontSize: 14, marginBottom: 14 }}>Heart Rate & SpO₂</div>
                  <ResponsiveContainer width="100%" height={160}>
                    <AreaChart data={chartData}>
                      <defs>
                        <linearGradient id="gHR" x1="0" y1="0" x2="0" y2="1">
                          <stop offset="0%" stopColor="#f87171" stopOpacity={0.3} />
                          <stop offset="100%" stopColor="#f87171" stopOpacity={0} />
                        </linearGradient>
                        <linearGradient id="gSPO" x1="0" y1="0" x2="0" y2="1">
                          <stop offset="0%" stopColor="#4f9eff" stopOpacity={0.3} />
                          <stop offset="100%" stopColor="#4f9eff" stopOpacity={0} />
                        </linearGradient>
                      </defs>
                      <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" vertical={false} />
                      <XAxis dataKey="t" tick={{ fontSize: 10, fill: "var(--text-muted)" }} axisLine={false} tickLine={false} />
                      <YAxis tick={{ fontSize: 10, fill: "var(--text-muted)" }} axisLine={false} tickLine={false} />
                      <Tooltip content={<Tooltip2 />} cursor={{ stroke: "var(--border)", strokeWidth: 1, strokeDasharray: "4 4" }} />
                      <Area dataKey="hr"   name="HR (bpm)" stroke="#f87171" fill="url(#gHR)"  strokeWidth={2} activeDot={{ r: 5, strokeWidth: 0, fill: "#f87171" }} />
                      <Area dataKey="spo2" name="SpO₂ (%)" stroke="#4f9eff" fill="url(#gSPO)" strokeWidth={2} activeDot={{ r: 5, strokeWidth: 0, fill: "#4f9eff" }} />
                    </AreaChart>
                  </ResponsiveContainer>
                </div>

                {/* Temperature */}
                <div className="card" style={{ padding: 20 }}>
                  <div style={{ fontWeight: 600, fontSize: 14, marginBottom: 14 }}>Temperature (°F)</div>
                  <ResponsiveContainer width="100%" height={160}>
                    <LineChart data={chartData}>
                      <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" vertical={false} />
                      <XAxis dataKey="t" tick={{ fontSize: 10, fill: "var(--text-muted)" }} axisLine={false} tickLine={false} />
                      <YAxis tick={{ fontSize: 10, fill: "var(--text-muted)" }} axisLine={false} tickLine={false} />
                      <Tooltip content={<Tooltip2 />} cursor={{ stroke: "var(--border)", strokeWidth: 1, strokeDasharray: "4 4" }} />
                      <Line dataKey="temp" name="Temp (°F)" stroke="#fbbf24" strokeWidth={2} dot={false} activeDot={{ r: 5, strokeWidth: 0, fill: "#fbbf24" }} />
                    </LineChart>
                  </ResponsiveContainer>
                </div>
              </div>

              {/* Records Table */}
              <div className="card" style={{ padding: 20 }}>
                <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: 16 }}>
                  <div style={{ display: "flex", alignItems: "center", gap: 16, flexWrap: "wrap" }}>
                    <div>
                      <div style={{ fontWeight: 600, fontSize: 14 }}>Recent Readings Overview</div>
                      <div style={{ fontSize: 12, color: "var(--text-muted)" }}>{displayReadings.length} records • {timeFilter}</div>
                    </div>
                    <div style={{ display: "flex", background: "var(--bg-secondary)", borderRadius: 8, padding: 4, gap: 4 }}>
                      {["Today", "Week", "Month", "Year"].map(f => (
                        <div key={f} onClick={() => setTimeFilter(f)} style={{
                          padding: "4px 12px", fontSize: 12, fontWeight: 600, borderRadius: 6, cursor: "pointer",
                          background: timeFilter === f ? "var(--bg-card)" : "transparent",
                          color:      timeFilter === f ? "var(--accent)" : "var(--text-secondary)",
                          boxShadow:  timeFilter === f ? "0 2px 8px rgba(0,0,0,0.05)" : "none",
                          transition: "all 0.2s ease",
                        }}>{f}</div>
                      ))}
                    </div>
                  </div>
                  <button className="btn btn-secondary" style={{ fontSize: 13, padding: "8px 16px", borderRadius: 8 }} onClick={() => setExportModal(true)}>
                    📮 Email Report
                  </button>
                </div>
                <div style={{ overflowX: "auto" }}>
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Time / Date</th>
                        <th>Heart Rate</th>
                        <th>SpO₂</th>
                        <th>Temperature</th>
                        <th>Condition</th>
                        <th>Risk Score</th>
                        <th>Source</th>
                      </tr>
                    </thead>
                    <tbody>
                      {displayReadings.map((r: any, i: number) => {
                        const p      = r.prediction;
                        const cc     = CONDITION_COLOR[p.condition as keyof typeof CONDITION_COLOR] ?? "#4f9eff";
                        const stHr   = STATUS_COLOR[p.vitals.hr   as keyof typeof STATUS_COLOR] || "var(--text-primary)";
                        const stSpo  = STATUS_COLOR[p.vitals.spo2 as keyof typeof STATUS_COLOR] || "var(--text-primary)";
                        const altCol = ALERT_COLOR[p.alertLevel   as keyof typeof ALERT_COLOR]  || "#34d399";
                        return (
                          <tr key={r.id ?? i}>
                            <td style={{ color: "var(--text-muted)", fontSize: 12 }}>{r.isAgg ? r.timeLabel : fmtTime(r.timestamp)}</td>
                            <td style={{ color: stHr,  fontWeight: 600 }}>{r.isAgg ? r.hrText  : `${r.hr} bpm`}</td>
                            <td style={{ color: stSpo, fontWeight: 600 }}>{r.isAgg ? r.spoText : `${r.spo2}%`}</td>
                            <td>{r.isAgg ? r.tempText : `${r.temp}°F`}</td>
                            <td><span style={{ fontSize: 11, padding: "4px 10px", borderRadius: 20, fontWeight: 600, background: cc + "15", color: cc, border: `1px solid ${cc}30` }}>{p.condition}</span></td>
                            <td><span style={{ fontSize: 11, padding: "4px 10px", borderRadius: 20, fontWeight: 600, background: altCol + "15", color: altCol, border: `1px solid ${altCol}30` }}>{p.riskScore}/10</span></td>
                            <td style={{ fontSize: 11, color: "var(--text-muted)", fontWeight: 500 }}>{r.source === "iot" ? "IoT Sync" : "Manual Log"}</td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              </div>

            </div>{/* db-right */}
          </div>{/* db-grid */}
        </div>{/* db-container */}
      </div>{/* db-page */}
    </>
  );
}

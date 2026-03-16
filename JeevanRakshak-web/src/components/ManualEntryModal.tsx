"use client";
import React, { useState } from "react"; // Component for manual override of IoT sensor data
import { useAuth } from "@/context/AuthContext";
import { saveReading } from "@/lib/firestore";
import toast from "react-hot-toast";

const ACTIVITY_OPTIONS = ["Sedentary", "Light", "Moderate", "Active", "Highly Active"];

interface Props {
  open: boolean;
  onClose: () => void;
}

export default function ManualEntryModal({ open, onClose }: Props) {
  const { user } = useAuth();
  const [form, setForm] = useState({
    hr: "", spo2: "", temp: "", sbp: "", dbp: "", activityLevel: "Moderate",
  });
  const [saving, setSaving] = useState(false);
  const [errors, setErrors] = useState<Record<string, string>>({});

  const set = (k: string, v: string) => {
    setForm((f) => ({ ...f, [k]: v }));
    setErrors((e) => ({ ...e, [k]: "" }));
  };

  const validate = () => {
    const e: Record<string, string> = {};
    const n = (k: string, lo: number, hi: number, label: string) => {
      const v = parseFloat(form[k as keyof typeof form]);
      if (isNaN(v) || v < lo || v > hi) e[k] = `${label}: ${lo}-${hi}`;
    };
    n("hr",  30,  220, "Heart Rate (bpm)");
    n("spo2",60,  100, "SpO\u2082 (%)");
    n("temp",90,  108, "Temperature (°F)");
    n("sbp", 60,  220, "Systolic BP (mmHg)");
    n("dbp", 40,  130, "Diastolic BP (mmHg)");
    return e;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const errs = validate();
    if (Object.keys(errs).length) { setErrors(errs); return; }
    if (!user) { toast.error("Not logged in"); return; }

    setSaving(true);
    try {
      await saveReading(user.uid, {
        hr:   parseFloat(form.hr),
        spo2: parseFloat(form.spo2),
        temp: parseFloat(form.temp),
        sbp:  parseFloat(form.sbp),
        dbp:  parseFloat(form.dbp),
        activityLevel: form.activityLevel,
        source: "manual",
      });
      toast.success("Reading saved & prediction updated");
      setForm({ hr: "", spo2: "", temp: "", sbp: "", dbp: "", activityLevel: "Moderate" });
      onClose();
    } catch {
      toast.error("Failed to save reading.");
    } finally {
      setSaving(false);
    }
  };

  if (!open) return null;

  const FIELDS = [
    { key: "hr",   label: "Heart Rate",     unit: "bpm",  type: "number", placeholder: "e.g. 75",   min: 30,  max: 220 },
    { key: "spo2", label: "SpO\u2082",      unit: "%",    type: "number", placeholder: "e.g. 98",   min: 60,  max: 100 },
    { key: "temp", label: "Temperature",    unit: "°F",   type: "number", placeholder: "e.g. 98.6", min: 90,  max: 108 },
    { key: "sbp",  label: "Systolic BP",    unit: "mmHg", type: "number", placeholder: "e.g. 118",  min: 60,  max: 220 },
    { key: "dbp",  label: "Diastolic BP",   unit: "mmHg", type: "number", placeholder: "e.g. 76",   min: 40,  max: 130 },
  ];

  return (
    <>
      {/* Backdrop */}
      <div onClick={onClose} style={{
        position: "fixed", inset: 0, background: "rgba(0,0,0,0.55)",
        backdropFilter: "blur(4px)", zIndex: 400,
      }} />

      {/* Slide-in panel */}
      <div style={{
        position: "fixed", top: 0, right: 0, bottom: 0, width: 420, zIndex: 500,
        background: "var(--bg-card)", borderLeft: "1px solid var(--border)",
        display: "flex", flexDirection: "column", overflow: "hidden",
        animation: "slideInRight 0.25s ease",
      }}>
        {/* Header */}
        <div style={{
          padding: "24px 28px 20px", borderBottom: "1px solid var(--border)",
          display: "flex", alignItems: "center", justifyContent: "space-between",
        }}>
          <div>
            <div style={{ fontFamily: "'Space Grotesk',sans-serif", fontWeight: 700, fontSize: 18 }}>
              Manual Data Entry
            </div>
            <div style={{ fontSize: 13, color: "var(--text-muted)", marginTop: 3 }}>
              Enter IoT sensor readings manually
            </div>
          </div>
          <button onClick={onClose} style={{
            background: "var(--bg-secondary)", border: "1px solid var(--border)",
            borderRadius: 8, width: 32, height: 32, cursor: "pointer",
            color: "var(--text-secondary)", fontSize: 18, display: "flex",
            alignItems: "center", justifyContent: "center",
          }}>×</button>
        </div>

        {/* Info bar */}
        <div style={{
          margin: "16px 28px 0", padding: "12px 14px", borderRadius: 10,
          background: "rgba(79,158,255,0.08)", border: "1px solid rgba(79,158,255,0.2)",
          fontSize: 12, color: "var(--text-secondary)", lineHeight: 1.6,
        }}>
          Data will be saved to Firebase and the AI model will run an instant prediction.
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} style={{
          flex: 1, overflowY: "auto", padding: "20px 28px",
          display: "flex", flexDirection: "column", gap: 16,
        }}>
          {FIELDS.map((f) => (
            <div key={f.key} className="form-group">
              <label className="form-label">
                {f.label}
                <span style={{ color: "var(--text-muted)", marginLeft: 4 }}>({f.unit})</span>
              </label>
              <div style={{ position: "relative" }}>
                <input
                  className="form-input"
                  type="number"
                  step="0.1"
                  min={f.min}
                  max={f.max}
                  placeholder={f.placeholder}
                  value={form[f.key as keyof typeof form]}
                  onChange={(e) => set(f.key, e.target.value)}
                  style={{ paddingRight: 52, borderColor: errors[f.key] ? "var(--accent-danger)" : undefined }}
                  required
                />
                <span style={{
                  position: "absolute", right: 12, top: "50%", transform: "translateY(-50%)",
                  fontSize: 12, color: "var(--text-muted)", pointerEvents: "none",
                }}>{f.unit}</span>
              </div>
              {errors[f.key] && (
                <span style={{ fontSize: 12, color: "var(--accent-danger)" }}>{errors[f.key]}</span>
              )}
            </div>
          ))}

          {/* Activity Level */}
          <div className="form-group">
            <label className="form-label">Activity Level</label>
            <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
              {ACTIVITY_OPTIONS.map((opt) => (
                <button key={opt} type="button"
                  onClick={() => set("activityLevel", opt)}
                  style={{
                    padding: "7px 14px", borderRadius: 8, fontSize: 13, cursor: "pointer",
                    border: "1px solid",
                    borderColor: form.activityLevel === opt ? "var(--accent)" : "var(--border)",
                    background: form.activityLevel === opt ? "rgba(79,158,255,0.12)" : "var(--bg-secondary)",
                    color: form.activityLevel === opt ? "var(--accent)" : "var(--text-secondary)",
                    fontWeight: form.activityLevel === opt ? 600 : 400,
                    transition: "all 0.15s",
                  }}>
                  {opt}
                </button>
              ))}
            </div>
          </div>
        </form>

        {/* Footer */}
        <div style={{
          padding: "16px 28px", borderTop: "1px solid var(--border)",
          display: "flex", gap: 12,
        }}>
          <button type="button" className="btn btn-secondary" onClick={onClose} style={{ flex: 1 }}>
            Cancel
          </button>
          <button
            className="btn btn-primary"
            onClick={handleSubmit as unknown as React.MouseEventHandler}
            disabled={saving}
            style={{ flex: 2, justifyContent: "center", opacity: saving ? 0.7 : 1 }}
          >
            {saving ? "Running prediction…" : "Save & Predict"}
          </button>
        </div>
      </div>

      <style>{`
        @keyframes slideInRight {
          from { transform: translateX(100%); opacity: 0; }
          to   { transform: translateX(0);    opacity: 1; }
        }
      `}</style>
    </>
  );
}

"use client";
import React, { useState, useEffect } from "react"; // Integrated device onboarding wizard for IoT synchronization
import { useAuth } from "@/context/AuthContext";
import { doc, getDoc, updateDoc, setDoc } from "firebase/firestore";
import { db } from "@/lib/firebase";
import toast from "react-hot-toast";

export default function SetupWizard() {
  const { user } = useAuth();
  const [isOpen, setIsOpen] = useState(false);
  const [loading, setLoading] = useState(true);
  const [step, setStep] = useState(1);
  const [saving, setSaving] = useState(false);

  const [formData, setFormData] = useState({
    name: "",
    gender: "",
    dob: "",
    familyEmail: "",
    thingspeakChannel: "",
    thingspeakKey: "",
  });

  useEffect(() => {
    if (!user) return;
    const checkSetup = async () => {
      try {
        const d = await getDoc(doc(db, "users", user.uid));
        if (!d.exists() || !d.data().onboardingCompleted) {
          setIsOpen(true);
          if (d.exists()) {
            setFormData({
              name: d.data().name || user.displayName || "",
              gender: d.data().gender || "",
              dob: d.data().dob || "",
              familyEmail: d.data().familyEmail || "",
              thingspeakChannel: d.data().thingspeakChannel || "",
              thingspeakKey: d.data().thingspeakKey || "",
            });
          } else {
            setFormData(prev => ({ ...prev, name: user.displayName || "" }));
          }
        }
      } catch (err) {
        console.error("Failed to check setup state", err);
      } finally {
        setLoading(false);
      }
    };
    checkSetup();
  }, [user]);

  const handleSave = async () => {
    if (!user) return;
    setSaving(true);
    try {
      await setDoc(doc(db, "users", user.uid), { ...formData, onboardingCompleted: true }, { merge: true });
      toast.success("Setup complete! Welcome to JeevanRakshak.");
      setIsOpen(false);
    } catch (err) {
      toast.error("Failed to save settings. Please try again.");
    } finally {
      setSaving(false);
    }
  };

  if (!isOpen || loading) return null;

  return (
    <div style={{
      position: "fixed", inset: 0, zIndex: 9999, background: "rgba(0,0,0,0.6)",
      backdropFilter: "blur(4px)", display: "flex", alignItems: "center", justifyContent: "center"
    }}>
      <div className="card fade-up" style={{ width: "90%", maxWidth: 500, padding: 32, background: "var(--bg-primary)" }}>
        
        <div style={{ display: "flex", gap: 8, marginBottom: 24, justifyContent: "center" }}>
          {[1,2,3].map(s => (
            <div key={s} style={{ 
              height: 4, width: 40, borderRadius: 2, 
              background: s <= step ? "var(--accent)" : "var(--border)",
              transition: "background 0.3s"
            }} />
          ))}
        </div>

        {step === 1 && (
          <div className="fade-up">
            <h2 style={{ fontSize: 24, marginBottom: 8 }}>Welcome to JeevanRakshak 👋</h2>
            <p style={{ color: "var(--text-secondary)", marginBottom: 24, fontSize: 14 }}>Let's set up your Smart Health Dashboard to get started.</p>
            
            <div className="form-group" style={{ marginBottom: 16 }}>
              <label className="form-label">What is your full name?</label>
              <input className="form-input" value={formData.name} onChange={e => setFormData({...formData, name: e.target.value})} placeholder="e.g. John Doe" />
            </div>

            <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 16, marginBottom: 24 }}>
              <div className="form-group">
                <label className="form-label">Gender</label>
                <select className="form-input" value={formData.gender} onChange={e => setFormData({...formData, gender: e.target.value})} style={{ appearance: "none" }}>
                  <option value="" disabled hidden>Select...</option>
                  <option value="Male">Male</option>
                  <option value="Female">Female</option>
                  <option value="Other">Other</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Date of Birth</label>
                <input type="date" className="form-input" value={formData.dob} onChange={e => setFormData({...formData, dob: e.target.value})} />
              </div>
            </div>
            
            <button className="btn btn-primary" style={{ width: "100%", justifyContent: "center" }} onClick={() => setStep(2)}>
              Continue
            </button>
          </div>
        )}

        {step === 2 && (
          <div className="fade-up">
            <h2 style={{ fontSize: 24, marginBottom: 8 }}>Emergency Contact 🚨</h2>
            <p style={{ color: "var(--text-secondary)", marginBottom: 24, fontSize: 14 }}>If your vitals become critical, we will automatically alert this contact.</p>
            
            <div className="form-group" style={{ marginBottom: 16 }}>
              <label className="form-label">Caregiver / Family Email</label>
              <input type="email" className="form-input" value={formData.familyEmail} onChange={e => setFormData({...formData, familyEmail: e.target.value})} placeholder="e.g. family@health.com" />
            </div>

            <div style={{ display: "flex", gap: 12 }}>
              <button className="btn btn-secondary" style={{ flex: 1, justifyContent: "center" }} onClick={() => setStep(1)}>Back</button>
              <button className="btn btn-primary" style={{ flex: 2, justifyContent: "center" }} onClick={() => setStep(3)}>Continue</button>
            </div>
          </div>
        )}

        {step === 3 && (
          <div className="fade-up">
            <h2 style={{ fontSize: 24, marginBottom: 8 }}>Connect IoT Device 🔌</h2>
            <p style={{ color: "var(--text-secondary)", marginBottom: 24, fontSize: 14 }}>To receive live data, enter your ThingSpeak Channel ID.</p>
            
            <div className="form-group" style={{ marginBottom: 16 }}>
              <label className="form-label">ThingSpeak Channel ID</label>
              <input className="form-input" value={formData.thingspeakChannel} onChange={e => setFormData({...formData, thingspeakChannel: e.target.value})} placeholder="e.g. 2456789" />
            </div>

            <div className="form-group" style={{ marginBottom: 24 }}>
              <label className="form-label">ThingSpeak Read API Key (optional)</label>
              <input type="password" className="form-input" value={formData.thingspeakKey} onChange={e => setFormData({...formData, thingspeakKey: e.target.value})} placeholder="API Key" />
            </div>

            <div style={{ display: "flex", gap: 12 }}>
              <button className="btn btn-secondary" style={{ flex: 1, justifyContent: "center" }} onClick={() => setStep(2)}>Back</button>
              <button disabled={saving} className="btn btn-primary" style={{ flex: 2, justifyContent: "center", opacity: saving ? 0.7 : 1 }} onClick={handleSave}>
                {saving ? "Saving..." : "Complete Setup"}
              </button>
            </div>
          </div>
        )}

      </div>
    </div>
  );
}

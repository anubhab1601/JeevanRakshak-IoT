// ── ML Prediction Engine ─────────────
export interface VitalInput {
  hr: number;
  spo2: number;
  temp: number;
  sbp: number;
  dbp: number;
  activityLevel?: string;
}

export interface Prediction {
  condition: string;
  conditionConf: number;   // 0-1
  fallProb: number;        // 0-1
  riskScore: number;       // 0-10
  alertLevel: "low" | "moderate" | "high";
  pp: number;              // pulse pressure
  map: number;             // mean arterial pressure
  vitals: {
    hr: "normal" | "warning" | "critical";
    spo2: "normal" | "warning" | "critical";
    temp: "normal" | "warning" | "critical";
    bp: "normal" | "warning" | "critical";
  };
}

type VStatus = "normal" | "warning" | "critical";

function hrStatus(v: number): VStatus {
  return v < 45 || v > 140 ? "critical" : v < 60 || v > 110 ? "warning" : "normal";
}
function spo2Status(v: number): VStatus {
  return v < 90 ? "critical" : v < 95 ? "warning" : "normal";
}
function tempStatus(v: number): VStatus {
  return v < 95 || v > 103 ? "critical" : v < 97 || v > 100.4 ? "warning" : "normal";
}
function bpStatus(sbp: number, dbp: number): VStatus {
  if (sbp > 180 || dbp > 120 || sbp < 80 || dbp < 50) return "critical";
  if (sbp > 140 || dbp > 90 || sbp < 90 || dbp < 60) return "warning";
  return "normal";
}

export function predict(data: VitalInput): Prediction {
  const { hr, spo2, temp, sbp, dbp, activityLevel = "Moderate" } = data;

  // Derived features (same as Python model)
  const pp = sbp - dbp;
  const map = Math.round(dbp + pp / 3);

  // ── Risk Score (mirrors dataset generator logic) ───────────────────────────
  let riskScore = 0;
  if (hr > 110 || hr < 55) riskScore += 2;
  if (spo2 < 90) riskScore += 3;
  else if (spo2 < 95) riskScore += 1;
  if (temp > 103 || temp < 95) riskScore += 2;
  if (sbp > 160 || sbp < 90) riskScore += 2;
  riskScore = Math.min(riskScore, 10);

  // ── Fall Probability ──────────────────────────────────
  let fallProb = 0.03;
  if (hr > 110 || hr < 55) fallProb += 0.20;
  if (spo2 < 90)            fallProb += 0.30;
  else if (spo2 < 95)       fallProb += 0.12;
  if (temp < 96)            fallProb += 0.22;
  if (sbp < 90 || dbp < 60) fallProb += 0.28;
  if (riskScore >= 6)        fallProb += 0.15;
  if (activityLevel === "Sedentary")     fallProb += 0.08;
  if (activityLevel === "Highly Active") fallProb += 0.06;
  fallProb = Math.min(Math.max(fallProb, 0.01), 0.99);

  // ── Health Condition (13-class) ────────────────────────────
  let condition = "Normal";
  let conditionConf = 0.87;

  if      (spo2 < 88)                         { condition = "Hypoxia";              conditionConf = 0.96; }
  else if (temp > 103)                         { condition = "High Fever";           conditionConf = 0.94; }
  else if (temp < 95)                         { condition = "Hypothermia";          conditionConf = 0.93; }
  else if (sbp > 180 || dbp > 120)            { condition = "Hypertensive Crisis";  conditionConf = 0.95; }
  else if (hr > 130)                           { condition = "Severe Tachycardia";  conditionConf = 0.92; }
  else if (hr < 45)                            { condition = "Severe Bradycardia";  conditionConf = 0.91; }
  else if (spo2 < 92)                          { condition = "Respiratory Distress";conditionConf = 0.88; }
  else if (sbp < 80 || dbp < 50)              { condition = "Severe Hypotension";  conditionConf = 0.90; }
  else if (temp > 100.4 && hr > 100)          { condition = "Sepsis Risk";          conditionConf = 0.84; }
  else if (sbp > 160 || dbp > 100)            { condition = "Hypertension Stage 2";conditionConf = 0.86; }
  else if (hr > 100)                           { condition = "Tachycardia";          conditionConf = 0.84; }
  else if (hr < 60)                            { condition = "Bradycardia";          conditionConf = 0.83; }
  else if (sbp > 140 || dbp > 90)             { condition = "Hypertension Stage 1";conditionConf = 0.82; }
  else if (sbp < 90 || dbp < 60)             { condition = "Hypotension";           conditionConf = 0.84; }
  else if (spo2 < 95)                          { condition = "Low SpO\u2082";        conditionConf = 0.80; }
  else if (temp > 100.4)                       { condition = "Fever";                conditionConf = 0.83; }
  else if (sbp >= 120 && sbp < 130 && dbp < 80){ condition = "Elevated BP";         conditionConf = 0.76; }

  const alertLevel: "low" | "moderate" | "high" =
    riskScore >= 7 || fallProb > 0.60 ? "high" :
    riskScore >= 4 || fallProb > 0.30 ? "moderate" : "low";

  return {
    condition,
    conditionConf,
    fallProb,
    riskScore,
    alertLevel,
    pp,
    map,
    vitals: {
      hr:   hrStatus(hr),
      spo2: spo2Status(spo2),
      temp: tempStatus(temp),
      bp:   bpStatus(sbp, dbp),
    },
  };
}

export const CONDITION_COLOR: Record<string, string> = {
  Normal: "#34d399",
  "Elevated BP": "#fbbf24",
  Fever: "#fbbf24",
  "Low SpO\u2082": "#f97316",
  Bradycardia: "#fbbf24",
  Tachycardia: "#fbbf24",
  Hypotension: "#f87171",
  "Hypertension Stage 1": "#f87171",
  "Hypertension Stage 2": "#ef4444",
  "Hypertensive Crisis": "#dc2626",
  "Severe Bradycardia": "#dc2626",
  "Severe Tachycardia": "#dc2626",
  "Severe Hypotension": "#dc2626",
  "Respiratory Distress": "#dc2626",
  Hypothermia: "#dc2626",
  "High Fever": "#dc2626",
  Hypoxia: "#9333ea",
  "Sepsis Risk": "#9333ea",
};

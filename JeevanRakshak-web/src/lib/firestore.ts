import {
  collection, addDoc, onSnapshot, query,
  orderBy, limit, serverTimestamp, Timestamp,
} from "firebase/firestore";
import { db } from "@/lib/firebase";
import { predict, VitalInput, Prediction } from "@/lib/predict";

export interface Reading {
  id?: string;
  hr: number;
  spo2: number;
  temp: number;
  sbp: number;
  dbp: number;
  lat: number;
  lng: number;
  activityLevel: string;
  source: "iot" | "manual";
  timestamp: Timestamp | null;
  prediction: Prediction;
}

/** Store a new reading for the given user. */
export async function saveReading(
  uid: string,
  vitals: VitalInput & { lat?: number; lng?: number; source?: "iot" | "manual" }
): Promise<void> {
  const pred = predict(vitals);
  await addDoc(collection(db, "users", uid, "readings"), {
    hr: vitals.hr,
    spo2: vitals.spo2,
    temp: vitals.temp,
    sbp: vitals.sbp,
    dbp: vitals.dbp,
    lat: vitals.lat ?? 0,
    lng: vitals.lng ?? 0,
    activityLevel: vitals.activityLevel ?? "Moderate",
    source: vitals.source ?? "manual",
    timestamp: serverTimestamp(),
    prediction: pred,
  });
}

/** Listen to the latest 30 readings in real time. Returns unsubscribe fn. */
export function subscribeReadings(
  uid: string,
  cb: (readings: Reading[]) => void
): () => void {
  const q = query(
    collection(db, "users", uid, "readings"),
    orderBy("timestamp", "desc"),
    limit(30)
  );
  return onSnapshot(q, (snap) => {
    const docs: Reading[] = snap.docs.map((d) => ({
      id: d.id,
      ...(d.data() as Omit<Reading, "id">),
    }));
    cb(docs);
  });
}

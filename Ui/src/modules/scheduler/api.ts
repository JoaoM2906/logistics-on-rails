import { PendingTrain, TrainContext, PathResult, ScheduleResult } from './types';

const API_URL = "http://localhost:8080/api/scheduler";

async function fetchJson<T>(url: string, options?: RequestInit): Promise<T> {
  const res = await fetch(url, options);
  if (!res.ok) {
    throw new Error(`API Error ${res.status}: ${await res.text()}`);
  }
  return await res.json();
}

export const schedulerApi = {

  // 1. Lista de Comboios
  getPendingTrains: async (): Promise<PendingTrain[]> => {
    return fetchJson<PendingTrain[]>(`${API_URL}/trains`);
  },

  // 2. Detalhes Reais (incluindo física da BD)
  getTrainContext: async (id: string): Promise<TrainContext> => {
    return fetchJson<TrainContext>(`${API_URL}/trains/context?id=${id}`);
  },

  // 3. Caminho Automático (calculado pelo RoutePlanner na BD)
  computeAutoPath: async (id: string): Promise<PathResult> => {
    return fetchJson<PathResult>(`${API_URL}/trains/path-auto?id=${id}`, { method: 'POST' });
  },

  // 4. Calcular Horário (TrafficScheduler + PhysicsEngine)
  computeSchedule: async (id: string): Promise<ScheduleResult> => {
    const javaData = await fetchJson<any>(`${API_URL}/trains/schedule?id=${id}`, { method: 'POST' });
    return adaptJavaToUI(javaData);
  },

  // 5. Commit
  commitSchedule: async (id: string): Promise<void> => {
    await fetchJson<void>(`${API_URL}/trains/commit?id=${id}`, { method: 'POST' });
  }
};

// --- ADAPTER (Mantemos apenas a formatação visual) ---
function adaptJavaToUI(javaData: any): ScheduleResult {
  const events = javaData.events || [];

  const passageTimes = events.map((e: any, index: number) => ({
    sequence: index + 1,
    locationName: `Facility ${e.facilityId}`,
    arrivalTime: formatTime(e.time),
    departureTime: formatTime(e.time),
    type: e.type
  }));

  const conflicts = (javaData.conflicts || []).map((c: any, index: number) => ({
    id: `c-${index}`,
    conflictingTrainCode: "Unknown",
    location: c.location || "Track Segment",
    startTime: formatTime(javaData.events[0]?.time), // Aproximação visual
    endTime: `+${c.durationMinutes} min`
  }));

  // Operações de Cruzamento baseadas nos conflitos
  const crossingOperations = (javaData.conflicts || []).map((c: any, index: number) => ({
    id: `op-${index}`,
    location: c.location || "Segment",
    action: "WAIT",
    startTime: "--:--",
    endTime: `+${c.durationMinutes} min`,
    reason: c.reason
  }));

  const lastEvent = events[events.length - 1];

  return {
    estimatedArrival: lastEvent ? lastEvent.time : new Date().toISOString(),
    conflicts: conflicts,
    crossingOperations: crossingOperations,
    passageTimes: passageTimes
  };
}

function formatTime(isoString: string): string {
  if (!isoString) return "--:--";
  return new Date(isoString).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
}
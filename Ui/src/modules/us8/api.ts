// ui/src/modules/us8/api.ts

export type PendingFreight = {
  id: string;
  client: string;
  origin: string;
  destination: string; // vem de dest (API) ou destination
  weight: number;
  type: string;
  status: string;
};

export type RouteStep = {
  sequence: number;
  station: string;
  action: string;
  cargo: string;
  time: string;
};

export type ConfirmRouteResult = {
  freightId: number;
  trainId: number;
  newStatus: string;
};

export type ConfirmRouteResponse = {
  ok: boolean;
  result: ConfirmRouteResult;
};

// IMPORTANTE (Tauri v1): usar 127.0.0.1 em vez de localhost
const API_BASE = "http://127.0.0.1:8080";

// Helper para validar resposta (mostra mais info no erro)
async function ensureOk(res: Response, msg: string) {
  if (!res.ok) {
    const text = await res.text().catch(() => "");
    throw new Error(`${msg} (HTTP ${res.status}) ${text}`);
  }
}

/**
 * GET /api/us8/pending-freights
 * Espera algo do género: { items: [...] }
 */
export async function fetchPendingFreights(): Promise<PendingFreight[]> {
  const res = await fetch(`${API_BASE}/api/us8/pending-freights`);
  await ensureOk(res, "Failed to fetch pending freights");

  const json = await res.json();

  return (json.items ?? []).map((f: any) => ({
    ...f,
    // compatível com ambos (API pode devolver "dest")
    destination: f.destination ?? f.dest,
    // garante sempre string no id (se a API vier como number)
    id: String(f.id),
  }));
}

/**
 * GET /api/us8/route-plan?freightId=XXXX
 * Espera algo do género: { steps: [...] }
 */
export async function fetchRoutePlan(
  freightId: string | number
): Promise<{ steps: RouteStep[] }> {
  const res = await fetch(
    `${API_BASE}/api/us8/route-plan?freightId=${encodeURIComponent(
      String(freightId)
    )}`
  );
  await ensureOk(res, "Failed to fetch route plan");

  return res.json();
}

/**
 * POST /api/us8/confirm-route?freightId=XXXX
 * Espera: { ok: true, result: { freightId, trainId, newStatus } }
 */
export async function confirmRoute(
  freightId: string | number
): Promise<ConfirmRouteResponse> {
  const res = await fetch(
    `${API_BASE}/api/us8/confirm-route?freightId=${encodeURIComponent(
      String(freightId)
    )}`,
    {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      // sem body (estamos a enviar freightId na query)
    }
  );

  await ensureOk(res, "Failed to confirm route");
  return res.json();
}

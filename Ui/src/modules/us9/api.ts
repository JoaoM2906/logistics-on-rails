export type StockItem = {
  id: string;
  name?: string;
  kind: 'loco' | 'wagon' | string;
  status: 'parked' | 'in-transit' | string;
  station?: string;
  finalDestination?: string;
  distance?: number;
};

const API_BASE = "http://127.0.0.1:8080";

async function ensureOk(res: Response, msg: string) {
  if (!res.ok) {
    const text = await res.text().catch(() => "");
    throw new Error(`${msg} (HTTP ${res.status}) ${text}`);
  }
}

export async function fetchStockForRoute(routeId: string | number): Promise<StockItem[]> {
  const res = await fetch(`${API_BASE}/api/us9/stock?routeId=${encodeURIComponent(String(routeId))}`);
  await ensureOk(res, "Failed to fetch stock for route");
  const json = await res.json();
  return (json.items ?? []).map((i: any) => ({
    id: String(i.id),
    name: i.name ?? i.unitName,
    kind: i.kind,
    status: i.status,
    station: i.station,
    finalDestination: i.finalDestination,
    distance: Number(i.distance ?? -1),
  }));
}

export async function assembleTrain(routeId: string | number, locoIds: number[], wagonIds: number[]): Promise<{ ok: boolean; trainId?: number }> {
  const body = { routeId: Number(routeId), locoIds, wagonIds };
  const res = await fetch(`${API_BASE}/api/us9/assemble`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  await ensureOk(res, 'Failed to assemble train');
  return res.json();
}

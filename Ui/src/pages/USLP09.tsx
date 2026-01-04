import React, { useMemo, useState } from 'react';
import { TrainFront, List, Loader2 } from 'lucide-react';
import { useRoute } from '../context/RouteContext';
import { fetchStockForRoute, assembleTrain } from '../modules/us9/api';

export default function USLP09() {
  const { route, stock = [], setStock, computeStockForRoute } = useRoute();
  const [selected, setSelected] = useState<string[]>([]);
  const [toast, setToast] = useState<string | null>(null);
  const [loadingList, setLoadingList] = useState(false);

  // fetch real stock from backend when route changes
  React.useEffect(() => {
    let mounted = true;
    async function load() {
      if (!route) return;
      setLoadingList(true);
      try {
        const items = await fetchStockForRoute(route.id);
        const mapped = items.map((i) => ({ id: String(i.id), kind: i.kind, status: i.status as any, station: i.station, finalDestination: i.finalDestination, distance: i.distance }));
        if (mounted) setStock(mapped);
      } catch (e) {
        console.error('Failed to load stock', e);
        if (mounted) setToast('Failed to load stock for route');
        setTimeout(() => setToast(null), 3000);
      } finally {
        if (mounted) setLoadingList(false);
      }
    }
    load();
    return () => { mounted = false; };
  }, [route, setStock]);

  // split stock into inTransit and parked (parked already has distance computed in context)
  const inTransit = useMemo(() => stock.filter((s) => s.status === 'in-transit'), [stock]);
  const parked = useMemo(() => stock.filter((s) => s.status === 'parked').sort((a, b) => (b.distance ?? -1) - (a.distance ?? -1)), [stock]);

  const toggle = (id: string) => {
    setSelected((prev) => (prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]));
  };

  const assemble = async () => {
    try {
      if (!route) {
        setToast('No route selected. Please define and confirm a route in Route Planner (US08).');
        return;
      }
      if (selected.length === 0) {
        setToast('Select at least one rolling stock item to assemble the train.');
        return;
      }

      // split selected ids by kind
      const selectedItems = stock.filter((s) => selected.includes(s.id));
      const locoIds = selectedItems.filter((s) => s.kind === 'loco').map((s) => Number(s.id)).filter(Number.isFinite);
      const wagonIds = selectedItems.filter((s) => s.kind === 'wagon').map((s) => Number(s.id)).filter(Number.isFinite);

      // call backend
      const res = await assembleTrain(route.id, locoIds, wagonIds);
      if (res && res.ok) {
        setToast(`Train assembled (id ${res.trainId}) for route ${route.id}`);
        // refresh stock from server
        try {
          const items = await fetchStockForRoute(route.id);
          // map api StockItem to RouteContext.StockItem
          const mapped = items.map((i) => ({ id: String(i.id), kind: i.kind, status: i.status as any, station: i.station, finalDestination: i.finalDestination, distance: i.distance }));
          setStock(mapped);
        } catch (e) {
          console.error('Failed to refresh stock', e);
        }
      } else {
        setToast('Failed to assemble train (server error)');
      }

      setTimeout(() => setToast(null), 4000);
      setSelected([]);
    } catch (err) {
      console.error('Assemble failed', err);
      setToast('Failed to assemble train. Check console for details.');
      setTimeout(() => setToast(null), 4000);
    }
  };

  const markArrived = () => {
    try {
      if (!route) {
        setToast('No route selected to complete.');
        setTimeout(() => setToast(null), 3000);
        return;
      }
      const lastStation = route.steps[route.steps.length - 1]?.station;
      if (!lastStation) {
        setToast('Route has no final station to mark arrival.');
        setTimeout(() => setToast(null), 3000);
        return;
      }

      const arriving = stock.filter((s) => s.status === 'in-transit' && s.finalDestination === lastStation);
      if (arriving.length === 0) {
        setToast(`No in-transit units scheduled to arrive at ${lastStation}.`);
        setTimeout(() => setToast(null), 3000);
        return;
      }

      const newStock = stock.map((s) => (s.status === 'in-transit' && s.finalDestination === lastStation) ? { ...s, status: 'parked', station: lastStation, finalDestination: undefined } : s);
      setStock(computeStockForRoute(route, newStock));

      setToast(`Marked ${arriving.length} unit(s) as arrived at ${lastStation}`);
      setTimeout(() => setToast(null), 4000);
    } catch (err) {
      console.error('Mark arrived failed', err);
      setToast('Failed to mark arrivals.');
      setTimeout(() => setToast(null), 3000);
    }
  };

  return (
    <div className="h-full w-full p-6 grid grid-cols-12 gap-6 bg-[#0b101b] text-slate-300">
      {/* Left: route summary */}
      <div className="col-span-3 flex flex-col gap-4">
        <h2 className="text-xl font-bold text-white flex items-center gap-2">
          <TrainFront className="text-blue-400" /> Train Assembler
        </h2>

        <div className="rounded-xl border border-white/10 bg-slate-900/40 p-4 flex flex-col gap-3">
          <div className="text-sm text-slate-400">Linked Route</div>
          {!route ? (
            <div className="text-sm text-slate-500">No route selected. Confirm a route in <span className="font-bold text-white">Route Planner (US08)</span>.</div>
          ) : (
            <div>
              <div className="text-xs font-mono text-slate-400">Route ID</div>
              <div className="text-emerald-400 font-bold text-lg mb-2">{route.id}</div>
              <div className="text-xs font-mono text-slate-400">Freight</div>
              <div className="text-white font-semibold mb-3">{route.freightId ?? '—'}</div>

              <div className="text-xs font-mono text-slate-400 mb-2">Stations</div>
              <div className="text-sm space-y-1">
                {route.steps.map((s, i) => (
                  <div key={i} className="flex justify-between text-sm bg-slate-800/30 p-2 rounded">
                    <div>
                      <div className="font-semibold text-white">{s.station}</div>
                      <div className="text-[11px] text-slate-400">{s.action} • {s.cargo}</div>
                    </div>
                    <div className="text-xs text-slate-400 self-center">{s.time}</div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Center: stock lists */}
      <div className="col-span-6 rounded-xl border border-white/10 bg-slate-900/40 p-4 flex flex-col h-full">
        <div className="flex items-center justify-between mb-4">
          <div className="flex items-center gap-2">
            <List className="text-slate-200" />
            <h3 className="text-lg font-bold text-white">Available Rolling Stock</h3>
          </div>
          <div className="text-sm text-slate-400">Select units to include in the train</div>
        </div>

        <div className="flex-1 overflow-y-auto space-y-4 pr-2">
          <div>
            <div className="text-sm text-slate-400 mb-2">In Transit</div>
            <div className="grid grid-cols-2 gap-3">
              {inTransit.length === 0 && <div className="text-sm text-slate-500 col-span-2 flex items-center gap-2"><Loader2/> No rolling stock in transit</div>}
              {inTransit.map((s) => (
                <label key={s.id} className="flex items-start gap-3 p-3 bg-slate-800/40 rounded border border-white/5">
                  <input type="checkbox" checked={selected.includes(s.id)} onChange={() => toggle(s.id)} />
                  <div>
                    <div className="font-semibold text-white">{s.id} <span className="text-[11px] text-slate-400">({s.kind})</span></div>
                    <div className="text-[12px] text-slate-400">Final destination: <span className="text-white">{s.finalDestination}</span></div>
                  </div>
                </label>
              ))}
            </div>
          </div>

          <div>
            <div className="text-sm text-slate-400 mb-2">Parked (sorted by distance from start, desc)</div>
            <div className="grid grid-cols-2 gap-3">
              {parked.length === 0 && <div className="text-sm text-slate-500 col-span-2">No parked rolling stock</div>}
              {parked.map((s) => (
                <label key={s.id} className="flex items-start gap-3 p-3 bg-slate-800/40 rounded border border-white/5">
                  <input type="checkbox" checked={selected.includes(s.id)} onChange={() => toggle(s.id)} />
                  <div>
                    <div className="font-semibold text-white">{s.id} <span className="text-[11px] text-slate-400">({s.kind})</span></div>
                    <div className="text-[12px] text-slate-400">Parked at: <span className="text-white">{s.station ?? '—'}</span></div>
                    <div className="text-[11px] text-slate-500">Distance metric: {s.distance >= 0 ? s.distance : '—'}</div>
                  </div>
                </label>
              ))}
            </div>
          </div>
        </div>

        <div className="mt-4 flex items-center gap-3">
          <button onClick={markArrived} className="py-2 px-4 bg-slate-700 hover:bg-slate-600 text-white rounded font-medium">Mark Arrived</button>
          <button onClick={assemble} className="ml-auto py-2 px-4 bg-emerald-500 hover:bg-emerald-600 text-white rounded font-bold">Assemble Train</button>
        </div>
      </div>

      {/* toast */}
      {toast && (
        <div className="fixed right-6 top-6 z-50">
          <div className="bg-[#0b1220] border border-white/10 text-white px-4 py-2 rounded shadow-lg">
            {toast}
          </div>
        </div>
      )}

      {/* Right: quick actions / help */}
      <div className="col-span-3 flex flex-col gap-4">
        <div className="rounded-xl border border-white/10 bg-slate-900/40 p-4">
          <div className="text-sm text-slate-400 mb-2">Selection Summary</div>
          <div className="text-sm text-white font-semibold">{selected.length} unit(s) selected</div>
          <div className="text-sm text-slate-400 mt-3">Rules:</div>
          <ul className="text-sm text-slate-400 list-disc ml-4 mt-1">
            <li>Distinguish between in-transit and parked units.</li>
            <li>When parked, show the station and list by distance from route start (descending).</li>
            <li>Use the route defined in <span className="font-bold">Route Planner (US08)</span>.</li>
          </ul>
        </div>

        <div className="rounded-xl border border-white/10 bg-slate-900/40 p-4 text-slate-400 text-sm">
          Tip: Select locomotives and carriages and then click <span className="font-bold text-white">Assemble Train</span> to assign them to the route.
        </div>
      </div>
    </div>
  );
}
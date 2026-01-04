import React, { useEffect, useMemo, useState } from "react";
import {
  Package,
  MapPin,
  ArrowRight,
  Truck,
  Layers,
  CheckCircle2,
} from "lucide-react";
import { PortugalMap } from "../components/ui/PortugalMap";
import {
  fetchPendingFreights,
  fetchRoutePlan,
  confirmRoute,
  type PendingFreight,
  type RouteStep,
  type ConfirmRouteResponse,
} from "../modules/us8/api";

export default function USLP08() {
  const [pendingFreights, setPendingFreights] = useState<PendingFreight[]>([]);
  const [selectedFreightId, setSelectedFreightId] = useState<string | null>(
    null
  );

  const [loadingList, setLoadingList] = useState(true);
  const [errorList, setErrorList] = useState<string | null>(null);

  const [routeSteps, setRouteSteps] = useState<RouteStep[]>([]);
  const [loadingSteps, setLoadingSteps] = useState(false);
  const [errorSteps, setErrorSteps] = useState<string | null>(null);

  // Confirm route state
  const [confirming, setConfirming] = useState(false);
  const [confirmError, setConfirmError] = useState<string | null>(null);
  const [confirmOk, setConfirmOk] = useState(false);

  // ---- helpers ----
  async function reloadPendingFreights(
    keepSelected = true,
    currentSelectedId: string | null = selectedFreightId
  ) {
    setLoadingList(true);
    setErrorList(null);

    try {
      const items = await fetchPendingFreights();
      setPendingFreights(items);

      if (keepSelected && currentSelectedId) {
        const stillExists = items.some((f) => f.id === currentSelectedId);
        if (!stillExists) {
          setSelectedFreightId(null);
          setRouteSteps([]);
        }
      }
    } catch (e: any) {
      setErrorList(e?.message ?? "Erro a carregar pending freights");
    } finally {
      setLoadingList(false);
    }
  }

  // 1) Load pending freights on mount (DB -> API -> UI)
  useEffect(() => {
    let cancelled = false;

    (async () => {
      try {
        setLoadingList(true);
        setErrorList(null);

        const items = await fetchPendingFreights();
        if (cancelled) return;

        setPendingFreights(items);

        // opcional: selecionar o 1º automaticamente
        // setSelectedFreightId(items[0]?.id ?? null);
      } catch (e: any) {
        if (cancelled) return;
        setErrorList(e?.message ?? "Erro a carregar pending freights");
      } finally {
        if (!cancelled) setLoadingList(false);
      }
    })();

    return () => {
      cancelled = true;
    };
  }, []);

  const selectedFreight = useMemo(
    () => pendingFreights.find((f) => f.id === selectedFreightId) ?? null,
    [pendingFreights, selectedFreightId]
  );

  // 2) Load route steps when selecting a freight (DB -> API -> UI)
  useEffect(() => {
    let cancelled = false;

    // clear confirm feedback when changing selection
    setConfirmError(null);
    setConfirmOk(false);

    if (!selectedFreightId) {
      setRouteSteps([]);
      setErrorSteps(null);
      setLoadingSteps(false);
      return;
    }

    (async () => {
      try {
        setLoadingSteps(true);
        setErrorSteps(null);

        const res = await fetchRoutePlan(selectedFreightId); // { steps: [...] }
        if (cancelled) return;

        setRouteSteps(res.steps ?? []);
      } catch (e: any) {
        if (cancelled) return;
        setErrorSteps(e?.message ?? "Erro a carregar route steps");
        setRouteSteps([]);
      } finally {
        if (!cancelled) setLoadingSteps(false);
      }
    })();

    return () => {
      cancelled = true;
    };
  }, [selectedFreightId]);

  // 3) Confirm route
  async function onConfirmRoute() {
    if (!selectedFreightId) return;

    const currentId = selectedFreightId;

    setConfirming(true);
    setConfirmError(null);
    setConfirmOk(false);

    try {
      const res: ConfirmRouteResponse = await confirmRoute(currentId);

      if (res?.ok) setConfirmOk(true);

      // refresh list (often confirmed freight disappears or status changes)
      await reloadPendingFreights(true, currentId);
    } catch (e: any) {
      setConfirmError(e?.message ?? "Erro ao confirmar rota");
      setConfirmOk(false);
    } finally {
      setConfirming(false);
    }
  }

  const canConfirm =
    !!selectedFreightId &&
    !loadingSteps &&
    !errorSteps &&
    routeSteps.length > 0 &&
    !confirming;

  return (
    <div className="h-full w-full p-6 grid grid-cols-12 gap-6 bg-[#0b101b]">
      {/* 1) LISTA (Esquerda) */}
      <div className="col-span-3 flex flex-col gap-4 h-full">
        <h2 className="text-xl font-bold text-white flex items-center gap-2">
          <Package className="text-blue-400" /> Pending Freight
        </h2>

        <div className="flex-1 overflow-y-auto space-y-3 pr-2 scrollbar-none">
          {loadingList && (
            <div className="text-slate-400 text-sm">A carregar...</div>
          )}

          {errorList && (
            <div className="text-red-400 text-sm">
              Erro: {errorList}
              <div className="text-slate-500 text-xs mt-1">
                Confirma que o Us8ApiServer está a correr em 127.0.0.1:8080
              </div>
            </div>
          )}

          {!loadingList && !errorList && pendingFreights.length === 0 && (
            <div className="text-slate-400 text-sm">Sem fretes pendentes.</div>
          )}

          {!loadingList &&
            !errorList &&
            pendingFreights.map((freight) => (
              <div
                key={freight.id}
                onClick={() => setSelectedFreightId(freight.id)}
                className={`
                  p-4 rounded-xl border cursor-pointer transition-all duration-200 group
                  ${
                    selectedFreightId === freight.id
                      ? "bg-blue-500/20 border-blue-500/50 shadow-[0_0_15px_rgba(59,130,246,0.2)]"
                      : "bg-slate-900/60 border-white/5 hover:bg-slate-800 hover:border-white/20"
                  }
                `}
              >
                <div className="flex justify-between items-start mb-2">
                  <span className="text-xs font-mono text-slate-400">
                    {freight.id}
                  </span>

                  {freight.status?.toLowerCase() === "urgent" && (
                    <span className="text-[10px] bg-red-500/20 text-red-400 px-2 rounded-full border border-red-500/20 animate-pulse">
                      URGENT
                    </span>
                  )}
                </div>

                <h3 className="text-white font-semibold text-sm">
                  {freight.client}
                </h3>

                <div className="mt-3 flex items-center gap-2 text-xs text-slate-300">
                  <span className="bg-slate-800 px-2 py-1 rounded flex items-center gap-1">
                    <MapPin size={10} /> {freight.origin}
                  </span>
                  <ArrowRight size={12} className="text-slate-500" />
                  <span className="bg-slate-800 px-2 py-1 rounded flex items-center gap-1">
                    <MapPin size={10} /> {freight.destination}
                  </span>
                </div>
              </div>
            ))}
        </div>
      </div>

      {/* 2) MAPA (Centro) */}
      <div className="col-span-6 rounded-xl border border-white/10 bg-slate-900/40 backdrop-blur overflow-hidden relative flex flex-col h-full shadow-xl">
        <div className="p-3 border-b border-white/5 bg-slate-900/50 backdrop-blur text-sm font-semibold text-white flex justify-between">
          <span>Route Visualization</span>
        </div>

        <div className="flex-1 relative bg-slate-900/50">
          {/* Se já tiveres o PortugalMap com routeSteps, usa isto: */}
          <PortugalMap routeSteps={routeSteps} />

          {!selectedFreightId && (
            <div className="absolute inset-0 bg-slate-900/80 backdrop-blur-sm flex items-center justify-center z-10">
              <p className="text-slate-400 flex items-center gap-2 border border-white/10 px-4 py-2 rounded-full bg-slate-900">
                <Truck className="text-blue-400" /> Select a freight to plan
                route
              </p>
            </div>
          )}
        </div>
      </div>

      {/* 3) ROUTE DEFINITION (Direita) */}
      <div className="col-span-3 flex flex-col h-full">
        <h2 className="text-xl font-bold text-white flex items-center gap-2 mb-4">
          <Layers className="text-emerald-400" /> Route Definition
        </h2>

        <div
          className={`flex-1 rounded-xl bg-slate-900/40 border border-white/10 p-4 flex flex-col ${
            !selectedFreightId ? "opacity-50 pointer-events-none" : ""
          }`}
        >
          {!selectedFreightId ? (
            <div className="h-full flex items-center justify-center text-xs text-slate-500">
              Waiting for selection...
            </div>
          ) : (
            <>
              <div className="mb-4 pb-4 border-b border-white/10">
                <p className="text-xs text-slate-400 uppercase">
                  Selected Freight
                </p>
                <p className="text-emerald-400 font-mono text-sm font-bold">
                  {selectedFreight?.id}
                </p>
                <p className="text-slate-300 text-xs mt-1">
                  {selectedFreight?.origin} → {selectedFreight?.destination}
                </p>

                {confirmError && (
                  <div className="mt-2 text-xs text-red-400">
                    Erro a confirmar: {confirmError}
                  </div>
                )}

                {confirmOk && !confirmError && (
                  <div className="mt-2 text-xs text-emerald-400 flex items-center gap-1">
                    <CheckCircle2 size={14} /> Rota confirmada com sucesso.
                  </div>
                )}
              </div>

              {/* TIMELINE */}
              <div className="flex-1 overflow-y-auto space-y-0 relative">
                {loadingSteps && (
                  <div className="text-slate-400 text-sm">A gerar rota...</div>
                )}

                {errorSteps && (
                  <div className="text-red-400 text-sm">Erro: {errorSteps}</div>
                )}

                {!loadingSteps && !errorSteps && routeSteps.length === 0 && (
                  <div className="h-full flex items-center justify-center text-xs text-slate-500">
                    Sem steps para este freight.
                  </div>
                )}

                {!loadingSteps && !errorSteps && routeSteps.length > 0 && (
                  <>
                    <div className="absolute left-[15px] top-2 bottom-2 w-[2px] bg-slate-700"></div>

                    {routeSteps.map((step) => (
                      <div
                        key={step.sequence}
                        className="relative pl-8 pb-6 group"
                      >
                        <div
                          className={`
                            absolute left-[9px] top-1 w-3.5 h-3.5 rounded-full border-2 border-slate-900 z-10
                            ${
                              step.action === "LOAD" || step.action === "UNLOAD"
                                ? "bg-emerald-500"
                                : "bg-slate-500"
                            }
                          `}
                        />

                        <div className="bg-slate-800/50 p-2 rounded border border-white/5 hover:border-emerald-500/30 transition-colors">
                          <div className="flex justify-between items-center mb-1">
                            <span className="text-sm font-bold text-white">
                              {step.station}
                            </span>
                            <span className="text-[10px] font-mono text-slate-400">
                              {step.time}
                            </span>
                          </div>

                          <div className="flex items-center gap-2">
                            <span
                              className={`
                                text-[10px] font-bold px-1.5 py-0.5 rounded
                                ${
                                  step.action === "LOAD"
                                    ? "bg-blue-500/20 text-blue-400"
                                    : step.action === "UNLOAD"
                                    ? "bg-emerald-500/20 text-emerald-400"
                                    : "bg-slate-700 text-slate-400"
                                }
                              `}
                            >
                              {step.action}
                            </span>

                            <span className="text-[11px] text-slate-300 truncate">
                              {step.cargo}
                            </span>
                          </div>
                        </div>
                      </div>
                    ))}
                  </>
                )}
              </div>

              <button
                className={`
                  mt-4 w-full py-3 text-white font-bold rounded transition-all
                  ${
                    canConfirm
                      ? "bg-emerald-500 hover:bg-emerald-600 shadow-[0_0_15px_rgba(16,185,129,0.3)]"
                      : "bg-slate-700 cursor-not-allowed opacity-70"
                  }
                `}
                disabled={!canConfirm}
                onClick={onConfirmRoute}
              >
                {confirming ? "CONFIRMING..." : "CONFIRM ROUTE"}
              </button>
            </>
          )}
        </div>
      </div>
    </div>
  );
}

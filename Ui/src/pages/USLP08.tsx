import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Package, MapPin, ArrowRight, Truck, Weight, Box, Layers } from 'lucide-react';
// IMPORTANTE: Verifica se este caminho está certo na tua pasta components!
// Se estiver apenas em components, remove o ".ui"
import { PortugalMap } from '../components/ui/PortugalMap';
import { useRoute } from '../context/RouteContext';

// --- MOCK DATA ---
const PENDING_FREIGHTS = [
    { id: 'FR-2026-001', client: 'AutoEuropa', origin: 'Lisboa', dest: 'Porto', weight: '450t', type: 'Automóveis', status: 'pending' },
    { id: 'FR-2026-002', client: 'Sines Log', origin: 'Faro', dest: 'Lisboa', weight: '1200t', type: 'Carvão', status: 'pending' },
    { id: 'FR-2026-003', client: 'IKEA Ind.', origin: 'Porto', dest: 'Coimbra', weight: '300t', type: 'Mobiliário', status: 'urgent' },
];

const MOCK_ROUTE_DETAILS = [
    { station: 'Lisboa Oriente', action: 'LOAD', cargo: '450t Automóveis', time: '08:00' },
    { station: 'Entroncamento', action: 'PASS', cargo: '-', time: '09:30' },
    { station: 'Coimbra-B', action: 'WAIT', cargo: 'Cruzamento', time: '10:45' },
    { station: 'Porto Campanhã', action: 'UNLOAD', cargo: '450t Automóveis', time: '12:00' },
];

export default function USLP08() {
    const [selectedFreight, setSelectedFreight] = useState<string | null>(null);
    const { setRoute, setStock, computeStockForRoute } = useRoute();
    const navigate = useNavigate();

    return (
        <div className="h-full w-full p-6 grid grid-cols-12 gap-6 bg-[#0b101b]">

            {/* 1. LISTA DE CARGAS (Esquerda) */}
            <div className="col-span-3 flex flex-col gap-4 h-full">
                <h2 className="text-xl font-bold text-white flex items-center gap-2">
                    <Package className="text-blue-400" /> Pending Freight
                </h2>

                <div className="flex-1 overflow-y-auto space-y-3 pr-2 scrollbar-none">
                    {PENDING_FREIGHTS.map((freight) => (
                        <div
                            key={freight.id}
                            onClick={() => {
                              setSelectedFreight(freight.id);
                              // create a preview route so the Train Assembler shows data immediately
                              const previewRoute = { id: `RT-preview-${freight.id}`, freightId: freight.id, steps: MOCK_ROUTE_DETAILS };
                              setRoute(previewRoute);
                              setStock(computeStockForRoute(previewRoute));
                            }}
                            className={`
                p-4 rounded-xl border cursor-pointer transition-all duration-200 group
                ${selectedFreight === freight.id
                                ? 'bg-blue-500/20 border-blue-500/50 shadow-[0_0_15px_rgba(59,130,246,0.2)]'
                                : 'bg-slate-900/60 border-white/5 hover:bg-slate-800 hover:border-white/20'}
              `}
                        >
                            <div className="flex justify-between items-start mb-2">
                                <span className="text-xs font-mono text-slate-400">{freight.id}</span>
                                {freight.status === 'urgent' && <span className="text-[10px] bg-red-500/20 text-red-400 px-2 rounded-full border border-red-500/20 animate-pulse">URGENT</span>}
                            </div>
                            <h3 className="text-white font-semibold text-sm">{freight.client}</h3>

                            <div className="mt-3 flex items-center gap-2 text-xs text-slate-300">
                                <span className="bg-slate-800 px-2 py-1 rounded flex items-center gap-1"><MapPin size={10}/> {freight.origin}</span>
                                <ArrowRight size={12} className="text-slate-500"/>
                                <span className="bg-slate-800 px-2 py-1 rounded flex items-center gap-1"><MapPin size={10}/> {freight.dest}</span>
                            </div>
                        </div>
                    ))}
                </div>
            </div>

            {/* 2. MAPA (Centro) */}
            <div className="col-span-6 rounded-xl border border-white/10 bg-slate-900/40 backdrop-blur overflow-hidden relative flex flex-col h-full shadow-xl">
                <div className="p-3 border-b border-white/5 bg-slate-900/50 backdrop-blur text-sm font-semibold text-white flex justify-between">
                    <span>Route Visualization</span>
                </div>
                <div className="flex-1 relative bg-slate-900/50">
                    <PortugalMap />

                    {!selectedFreight && (
                        <div className="absolute inset-0 bg-slate-900/80 backdrop-blur-sm flex items-center justify-center z-10">
                            <p className="text-slate-400 flex items-center gap-2 border border-white/10 px-4 py-2 rounded-full bg-slate-900">
                                <Truck className="text-blue-400" /> Select a freight to plan route
                            </p>
                        </div>
                    )}
                </div>
            </div>

            {/* 3. CONSTRUTOR DE ROTA (Direita) */}
            <div className="col-span-3 flex flex-col h-full">
                <h2 className="text-xl font-bold text-white flex items-center gap-2 mb-4">
                    <Layers className="text-emerald-400" /> Route Definition
                </h2>

                <div className={`flex-1 rounded-xl bg-slate-900/40 border border-white/10 p-4 flex flex-col ${!selectedFreight ? 'opacity-50 pointer-events-none' : ''}`}>

                    {!selectedFreight ? (
                        <div className="h-full flex items-center justify-center text-xs text-slate-500">Waiting for selection...</div>
                    ) : (
                        <>
                            <div className="mb-4 pb-4 border-b border-white/10">
                                <p className="text-xs text-slate-400 uppercase">Generating Route ID</p>
                                <p className="text-emerald-400 font-mono text-lg font-bold">RT-8842-X</p>
                            </div>

                            {/* TIMELINE */}
                            <div className="flex-1 overflow-y-auto space-y-0 relative">
                                <div className="absolute left-[15px] top-2 bottom-2 w-[2px] bg-slate-700"></div>

                                {MOCK_ROUTE_DETAILS.map((step, idx) => (
                                    <div key={idx} className="relative pl-8 pb-6 group">
                                        <div className={`
                       absolute left-[9px] top-1 w-3.5 h-3.5 rounded-full border-2 border-slate-900 z-10
                       ${step.action === 'LOAD' || step.action === 'UNLOAD' ? 'bg-emerald-500' : 'bg-slate-500'}
                     `}></div>

                                        <div className="bg-slate-800/50 p-2 rounded border border-white/5 hover:border-emerald-500/30 transition-colors">
                                            <div className="flex justify-between items-center mb-1">
                                                <span className="text-sm font-bold text-white">{step.station}</span>
                                                <span className="text-[10px] font-mono text-slate-400">{step.time}</span>
                                            </div>

                                            <div className="flex items-center gap-2">
                         <span className={`
                           text-[10px] font-bold px-1.5 py-0.5 rounded
                           ${step.action === 'LOAD' ? 'bg-blue-500/20 text-blue-400' :
                             step.action === 'UNLOAD' ? 'bg-emerald-500/20 text-emerald-400' :
                                 'bg-slate-700 text-slate-400'}
                         `}>
                           {step.action}
                         </span>
                                            </div>
                                        </div>
                                    </div>
                                ))}
                            </div>

                            <button
                                onClick={() => {
                                  const newRoute = { id: 'RT-8842-X', freightId: selectedFreight ?? undefined, steps: MOCK_ROUTE_DETAILS };
                                  setRoute(newRoute);
                                  // compute and set stock relative to this route
                                  setStock(computeStockForRoute(newRoute));
                                  navigate('/uslp09');
                                }}
                                className="mt-4 w-full py-3 bg-emerald-500 hover:bg-emerald-600 text-white font-bold rounded shadow-[0_0_15px_rgba(16,185,129,0.3)] transition-all">
                                CONFIRM ROUTE
                            </button>
                        </>
                    )}
                </div>
            </div>
        </div>
    );
}
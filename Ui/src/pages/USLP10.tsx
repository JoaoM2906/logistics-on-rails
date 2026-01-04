import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { schedulerApi } from '../modules/scheduler/api';
import { PendingTrain, ScheduleResult } from '../modules/scheduler/types';
import { MOCK_STATIONS } from '../modules/dashboard/mapData';
import {
    Activity, TrainFront, PlayCircle, CheckSquare, Square, Clock,
    X, CheckCircle, Timer, AlertTriangle, ArrowRight, MapPin, GitCommit
} from 'lucide-react';

// --- UTILS DE FORMATAÇÃO (ROBUSTOS) ---

const resolveName = (loc: string) => {
    if (!loc) return "Linha";
    const id = loc.replace(/\D/g, "");
    const st = MOCK_STATIONS.find(s => s.id === id);
    return st ? st.name : loc;
};

// Formata HH:MM:SS
const formatTime = (isoStr: string | null | undefined) => {
    if (!isoStr) return "--:--:--";
    try {
        const d = new Date(isoStr);
        if (isNaN(d.getTime())) return isoStr.split('.')[0] || "--:--:--"; // Fallback se já vier formatado
        return d.toLocaleTimeString('pt-PT', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
    } catch { return "--:--:--" }
};

// Formata "3m 9s"
const formatDuration = (ms: number) => {
    if (!ms || ms < 1000) return "";
    const seconds = Math.floor(ms / 1000);
    if (seconds < 60) return `${seconds}s`;
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;
    if (remainingSeconds === 0) return `${minutes}m`;
    return `${minutes}m ${remainingSeconds}s`;
};

// --- LOGICA DE DADOS ---

const groupPassages = (rawPassages: any[]) => {
    if (!rawPassages) return [];
    const grouped: any[] = [];

    rawPassages.forEach(pt => {
        const realName = resolveName(pt.locationName);
        const last = grouped[grouped.length - 1];

        // Agrupar Saída com a Entrada da mesma estação
        if (last && last.locationName === realName) {
            last.departureTime = pt.departureTime || pt.arrivalTime;
            if (pt.type === 'WAIT') last.isConflict = true;
            // Se o segundo evento for STOP, a linha inteira conta como paragem
            if (pt.type === 'STOP') last.isStop = true;
        } else {
            grouped.push({
                locationName: realName,
                arrivalTime: pt.arrivalTime || pt.departureTime,
                departureTime: pt.departureTime || pt.arrivalTime,
                type: pt.type,
                isConflict: pt.type === 'WAIT',
                isStop: pt.type === 'STOP' // Se o primeiro evento já for STOP
            });
        }
    });
    return grouped;
};

// Ajusta a simulação para começar na hora definida pelo User
const realignSchedule = (train: PendingTrain, originalSchedule: ScheduleResult): ScheduleResult => {
    try {
        const passages = [...originalSchedule.passageTimes];
        if (passages.length === 0) return originalSchedule;

        const userStartTs = new Date(train.plannedDeparture).getTime();
        const firstPoint = passages.find(p => p.departureTime || p.arrivalTime);
        if (!firstPoint) return originalSchedule;

        const simStartTs = new Date(firstPoint.departureTime || firstPoint.arrivalTime).getTime();
        if (isNaN(userStartTs) || isNaN(simStartTs)) return originalSchedule;

        const shiftedPassages = passages.map(pt => {
            const arrTs = pt.arrivalTime ? new Date(pt.arrivalTime).getTime() : null;
            const depTs = pt.departureTime ? new Date(pt.departureTime).getTime() : null;

            return {
                ...pt,
                arrivalTime: arrTs ? new Date(userStartTs + (arrTs - simStartTs)).toISOString() : null,
                departureTime: depTs ? new Date(userStartTs + (depTs - simStartTs)).toISOString() : null
            };
        });

        const lastEvent = shiftedPassages[shiftedPassages.length - 1];
        return {
            ...originalSchedule,
            estimatedArrival: lastEvent.arrivalTime || lastEvent.departureTime || "",
            passageTimes: shiftedPassages
        };
    } catch (e) { return originalSchedule; }
};

// --- COMPONENTE DO MODAL (ESTRUTURA IDENTICA À IMAGEM) ---

const ScenarioReportModal = ({ results, onClose, onCommit }: any) => {
    if (!results) return null;

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/90 backdrop-blur-sm">
            <div className="bg-[#0f172a] border border-white/10 rounded-xl w-full max-w-[90vw] h-[90vh] flex flex-col shadow-2xl">

                {/* Header */}
                <div className="p-5 border-b border-white/10 bg-slate-900 flex justify-between items-start">
                    <div>
                        <h2 className="text-xl font-bold text-white flex items-center gap-2">
                            <Activity className="text-blue-500" size={20}/> Validação de Cenário Global
                        </h2>
                        <p className="text-slate-400 text-xs mt-1">Simulação física cruzada de {results.length} comboios.</p>
                    </div>
                    <button onClick={onClose}><X className="text-slate-400 hover:text-white" /></button>
                </div>

                {/* Conteúdo Scrollável */}
                <div className="flex-1 overflow-y-auto p-6 bg-[#0b101b]">
                    <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                        {results.map(({ train, schedule }: any) => {
                            const rows = groupPassages(schedule.passageTimes);

                            // Métricas de Topo
                            const startStr = rows[0] ? formatTime(rows[0].departureTime || rows[0].arrivalTime) : "--:--:--";
                            const endStr = rows[rows.length-1] ? formatTime(rows[rows.length-1].arrivalTime) : "--:--:--";

                            // Calc Duração Total
                            let totalStr = "~--";
                            if(rows.length > 0) {
                                const s = new Date(rows[0].departureTime || rows[0].arrivalTime).getTime();
                                const e = new Date(rows[rows.length-1].arrivalTime).getTime();
                                if(!isNaN(s) && !isNaN(e)) totalStr = formatDuration(e - s);
                            }

                            return (
                                <div key={train.id} className="bg-[#111827] border border-gray-800 rounded-lg overflow-hidden flex flex-col">

                                    {/* Info Comboio */}
                                    <div className="p-4 border-b border-gray-800 flex justify-between items-center bg-[#1f2937]/50">
                                        <div>
                                            <h3 className="text-xl font-bold text-white">{train.code}</h3>
                                            <p className="text-[10px] text-gray-400 uppercase tracking-wider">{resolveName(train.origin)} → {resolveName(train.destination)}</p>
                                        </div>
                                        <span className="bg-green-900/30 text-green-400 border border-green-900/50 text-[10px] px-2 py-1 rounded font-bold uppercase flex items-center gap-1">
                                            <CheckCircle size={12}/> Validado
                                        </span>
                                    </div>

                                    {/* Métricas Rápidas (Estilo Dashboard) */}
                                    <div className="grid grid-cols-3 border-b border-gray-800 bg-[#1f2937]/20">
                                        <div className="p-3 text-center border-r border-gray-800">
                                            <div className="text-[9px] text-gray-500 uppercase font-bold">Partida Definida</div>
                                            <div className="text-gray-200 font-mono text-sm">{startStr}</div>
                                        </div>
                                        <div className="p-3 text-center border-r border-gray-800">
                                            <div className="text-[9px] text-gray-500 uppercase font-bold">Tempo Total</div>
                                            <div className="text-blue-400 font-mono text-sm">~{totalStr}</div>
                                        </div>
                                        <div className="p-3 text-center">
                                            <div className="text-[9px] text-gray-500 uppercase font-bold">Chegada Estimada</div>
                                            <div className="text-gray-200 font-mono text-sm">{endStr}</div>
                                        </div>
                                    </div>

                                    {/* Tabela Detalhada (Igual Imagem 1) */}
                                    <div className="flex-1 overflow-y-auto max-h-[500px]">
                                        {/* Cabeçalho Tabela */}
                                        <div className="grid grid-cols-[1fr_auto_80px] px-4 py-2 bg-[#1f2937] text-[10px] text-gray-500 font-bold uppercase tracking-wider border-b border-gray-800">
                                            <div>Location</div>
                                            <div className="text-right pr-4">Arrival ➝ Departure</div>
                                            <div className="text-right">Status</div>
                                        </div>

                                        {rows.map((pt: any, idx: number) => {
                                            // Calc tempo de paragem
                                            let stopTime = 0;
                                            if(pt.arrivalTime && pt.departureTime) {
                                                stopTime = new Date(pt.departureTime).getTime() - new Date(pt.arrivalTime).getTime();
                                            }
                                            const showStop = stopTime > 1000; // > 1s mostra paragem

                                            // Estilos
                                            const isConflict = pt.isConflict;

                                            return (
                                                <div key={idx} className="grid grid-cols-[1fr_auto_80px] items-center px-4 py-3 border-b border-gray-800/50 hover:bg-white/5 transition-colors group">

                                                    {/* Coluna 1: Nome */}
                                                    <div className="flex items-center gap-3">
                                                        <MapPin size={12} className={isConflict ? "text-red-500" : "text-gray-600 group-hover:text-gray-400"}/>
                                                        <span className={`text-sm font-medium ${isConflict ? 'text-red-400' : 'text-gray-300'}`}>
                                                            {pt.locationName}
                                                        </span>
                                                    </div>

                                                    {/* Coluna 2: Tempos (Azul) + Paragem (Amarelo) */}
                                                    <div className="text-right pr-4">
                                                        <div className={`font-mono text-xs ${isConflict ? 'text-red-300' : 'text-blue-300'}`}>
                                                            {formatTime(pt.arrivalTime)} <span className="text-gray-600 mx-1">→</span> {formatTime(pt.departureTime)}
                                                        </div>
                                                        {showStop && (
                                                            <div className={`text-[10px] font-mono mt-0.5 flex items-center justify-end gap-1 ${isConflict ? 'text-red-500' : 'text-[#eab308]'}`}>
                                                                <Timer size={10}/> Stop: {formatDuration(stopTime)}
                                                            </div>
                                                        )}
                                                    </div>

                                                    {/* Coluna 3: Badge Status */}
                                                    <div className="text-right">
                                                        {isConflict ? (
                                                            <span className="bg-red-500/10 text-red-500 border border-red-500/20 px-2 py-0.5 rounded text-[10px] font-bold uppercase">WAIT</span>
                                                        ) : (
                                                            <span className="bg-[#1f2937] text-gray-500 border border-gray-700 px-2 py-0.5 rounded text-[10px] font-bold uppercase">PASS</span>
                                                        )}
                                                    </div>

                                                </div>
                                            )
                                        })}
                                    </div>
                                </div>
                            );
                        })}
                    </div>
                </div>

                {/* Footer */}
                <div className="p-5 border-t border-white/10 bg-slate-900 flex justify-end gap-3">
                    <button onClick={onClose} className="text-slate-400 hover:text-white px-4 text-sm">Voltar</button>
                    <button onClick={onCommit} className="bg-blue-600 hover:bg-blue-500 text-white px-6 py-2 rounded font-bold text-sm shadow-lg flex items-center gap-2">
                        <GitCommit size={16}/> Confirmar Despacho
                    </button>
                </div>
            </div>
        </div>
    );
};

// --- ECRÃ PRINCIPAL ---

export default function SchedulerList() {
    const [trains, setTrains] = useState<PendingTrain[]>([]);
    const [selectedIds, setSelectedIds] = useState<Set<string>>(new Set());
    const [simulating, setSimulating] = useState(false);
    const [simulationResults, setSimulationResults] = useState<any>(null);
    const navigate = useNavigate();

    // Load inicial
    useEffect(() => {
        schedulerApi.getPendingTrains().then(data => {
            setTrains(data);
            setSelectedIds(new Set(data.map(t => t.id))); // Auto-select all para demo
        });
    }, []);

    const handleSimulation = async () => {
        if(selectedIds.size === 0) return;
        setSimulating(true);
        const res = [];
        try {
            const list = trains.filter(t => selectedIds.has(t.id));
            for(const t of list) {
                const schedule = await schedulerApi.computeSchedule(t.id);
                res.push({ train: t, schedule: realignSchedule(t, schedule) });
            }
            setSimulationResults(res);
        } catch(e) { console.error(e); }
        finally { setSimulating(false); }
    };

    const handleCommit = async () => {
        if(!simulationResults) return;
        for(const r of simulationResults) await schedulerApi.commitSchedule(r.train.id);
        setSimulationResults(null);
        // Recarregar lista ou atualizar status localmente
        setTrains(prev => prev.map(t => selectedIds.has(t.id) ? { ...t, status: 'SCHEDULED' } : t));
    };

    const toggleSelection = (id: string) => {
        const s = new Set(selectedIds);
        s.has(id) ? s.delete(id) : s.add(id);
        setSelectedIds(s);
    };

    const updateTime = (id: string, val: string) => {
        setTrains(prev => prev.map(t => {
            if(t.id !== id) return t;
            const d = new Date(t.plannedDeparture);
            const [h,m] = val.split(':');
            d.setHours(Number(h), Number(m));
            return { ...t, plannedDeparture: d.toISOString() };
        }));
    };

    return (
        <div className="h-full bg-[#0b101b] p-8 font-sans overflow-y-auto" style={{ backgroundImage: 'radial-gradient(circle at 50% 0%, #1e293b 0%, #0b101b 60%)' }}>

            {simulationResults && <ScenarioReportModal results={simulationResults} onClose={() => setSimulationResults(null)} onCommit={handleCommit} />}

            <div className="flex justify-between items-end mb-8 border-b border-white/10 pb-6">
                <div>
                    <h1 className="text-3xl font-bold text-white">Global Dispatch Board</h1>
                    <p className="text-slate-400 text-xs mt-1">Gestão de tráfego e validação de horários.</p>
                </div>
                <button onClick={handleSimulation} disabled={simulating} className="flex items-center gap-2 px-6 py-3 bg-blue-600 hover:bg-blue-500 text-white rounded-lg font-bold shadow-lg transition-all">
                    {simulating ? <Activity className="animate-spin" size={18}/> : <PlayCircle size={18}/>}
                    VALIDAR CENÁRIO ({selectedIds.size})
                </button>
            </div>

            <div className="rounded-xl border border-white/10 bg-slate-900/40 backdrop-blur overflow-hidden">
                <table className="w-full text-left">
                    <thead className="bg-white/5 text-xs uppercase text-slate-400 font-bold">
                    <tr>
                        <th className="p-4 w-10 text-center">Sel.</th>
                        <th className="p-4">Comboio</th>
                        <th className="p-4">Rota</th>
                        <th className="p-4">Partida</th>
                        <th className="p-4">Status</th>
                        <th className="p-4 text-right">Ação</th>
                    </tr>
                    </thead>
                    <tbody className="divide-y divide-white/5 text-sm text-slate-300">
                    {trains.map(t => {
                        const sel = selectedIds.has(t.id);
                        return (
                            <tr key={t.id} className={sel ? 'bg-blue-500/5' : ''}>
                                <td className="p-4 text-center">
                                    <button onClick={() => toggleSelection(t.id)} className="text-slate-400 hover:text-white">
                                        {sel ? <CheckSquare className="text-blue-400"/> : <Square/>}
                                    </button>
                                </td>
                                <td className="p-4 font-bold text-white flex items-center gap-3">
                                    <TrainFront size={18} className={t.status === 'SCHEDULED' ? "text-green-400" : "text-slate-500"}/>
                                    {t.code}
                                </td>
                                <td className="p-4 text-xs text-slate-400">
                                    {resolveName(t.origin)} <ArrowRight size={10} className="inline"/> {resolveName(t.destination)}
                                </td>
                                <td className="p-4">
                                    <div className="flex items-center gap-2 bg-black/20 border border-white/10 rounded px-2 py-1 w-fit">
                                        <Clock size={14} className="text-slate-500"/>
                                        <input type="time"
                                               value={new Date(t.plannedDeparture).toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'})}
                                               onChange={(e) => updateTime(t.id, e.target.value)}
                                               className="bg-transparent border-none text-white font-mono text-xs focus:outline-none w-16"
                                        />
                                    </div>
                                </td>
                                <td className="p-4">
                                        <span className={`text-[10px] font-bold px-2 py-1 rounded border uppercase ${t.status === 'SCHEDULED' ? 'bg-green-500/10 text-green-400 border-green-500/20' : 'bg-slate-700/50 text-slate-400 border-white/10'}`}>
                                            {t.status}
                                        </span>
                                </td>
                                <td className="p-4 text-right">
                                    <button onClick={() => navigate(`/scheduler/train/${t.id}`)} className="text-slate-400 hover:text-white"><ArrowRight size={16}/></button>
                                </td>
                            </tr>
                        )
                    })}
                    </tbody>
                </table>
            </div>
        </div>
    );
}
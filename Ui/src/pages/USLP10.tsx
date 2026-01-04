import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { schedulerApi } from '../modules/scheduler/api';
import { PendingTrain, ScheduleResult } from '../modules/scheduler/types';
import { MOCK_STATIONS } from '../modules/dashboard/mapData';
import {
    Activity, TrainFront, PlayCircle, CheckSquare, Square, Clock,
    X, CheckCircle, Timer, AlertOctagon, GitCommit, AlertTriangle, ArrowRight, TrendingUp
} from 'lucide-react';

// --- HELPERS ---

const resolveName = (loc: string) => {
    if (!loc) return "Linha";
    const id = loc.replace(/\D/g, "");
    const st = MOCK_STATIONS.find(s => s.id === id);
    return st ? st.name : loc;
};

// Formata apenas a hora, ignorando a data
const formatTimeOnly = (dateObj: Date) => {
    if (isNaN(dateObj.getTime())) return "--:--:--";
    return dateObj.toLocaleTimeString('pt-PT', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
};

const safeTime = (val: string | null | undefined) => {
    if (!val) return "--:--:--";
    const d = new Date(val);
    if (!isNaN(d.getTime())) return formatTimeOnly(d);

    // Fallback para strings simples HH:MM:SS
    if (val.includes(':')) return val.split('.')[0];
    return "--:--:--";
};

const formatDuration = (ms: number) => {
    if (ms < 1000) return "";
    const seconds = Math.floor(ms / 1000);
    if (seconds < 60) return `${seconds}s`;
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;
    if (remainingSeconds === 0) return `${minutes}m`;
    return `${minutes}m ${remainingSeconds}s`;
};

// --- ALGORITMO DE AGRUPAMENTO ---
const groupPassages = (rawPassages: any[]) => {
    if (!rawPassages) return [];
    const grouped: any[] = [];

    rawPassages.forEach(pt => {
        const realName = resolveName(pt.locationName);
        const last = grouped[grouped.length - 1];

        if (last && last.locationName === realName) {
            last.departureTime = pt.departureTime || pt.arrivalTime;
            if (pt.type === 'WAIT') last.isConflict = true;
            if (pt.type === 'STOP') last.isStop = true;
        } else {
            grouped.push({
                locationName: realName,
                arrivalTime: pt.arrivalTime || pt.departureTime,
                departureTime: pt.departureTime || pt.arrivalTime,
                type: pt.type,
                isConflict: pt.type === 'WAIT',
                isStop: pt.type === 'STOP'
            });
        }
    });
    return grouped;
};

// --- REALINHAMENTO TEMPORAL ABSOLUTO ---
const realignSchedule = (train: PendingTrain, originalSchedule: ScheduleResult): ScheduleResult => {
    try {
        const passages = [...originalSchedule.passageTimes];
        if (passages.length === 0) return originalSchedule;

        // 1. Obter a HORA desejada (Input User)
        const targetDate = new Date(train.plannedDeparture);
        if (isNaN(targetDate.getTime())) return originalSchedule;

        // 2. Obter a HORA atual da simulação (Primeiro Ponto)
        const firstPoint = passages.find(p => p.departureTime || p.arrivalTime);
        if (!firstPoint) return originalSchedule;

        const simStartStr = firstPoint.departureTime || firstPoint.arrivalTime;
        const simDate = new Date(simStartStr || "");
        if (isNaN(simDate.getTime())) return originalSchedule;

        // 3. Calcular a diferença exata em MS
        const deltaMs = targetDate.getTime() - simDate.getTime();

        // 4. Aplicar o Delta a TODOS os pontos
        const shiftedPassages = passages.map(pt => {
            const arrDate = pt.arrivalTime ? new Date(pt.arrivalTime) : null;
            const depDate = pt.departureTime ? new Date(pt.departureTime) : null;

            return {
                ...pt,
                arrivalTime: arrDate ? new Date(arrDate.getTime() + deltaMs).toISOString() : "",
                departureTime: depDate ? new Date(depDate.getTime() + deltaMs).toISOString() : ""
            };
        });

        const lastEvent = shiftedPassages[shiftedPassages.length - 1];
        const newEstimatedArrival = lastEvent.arrivalTime || lastEvent.departureTime || "";

        return {
            ...originalSchedule,
            estimatedArrival: newEstimatedArrival,
            passageTimes: shiftedPassages
        };

    } catch (e) {
        console.error("Erro no realinhamento:", e);
        return originalSchedule;
    }
};


// --- MODAL ---
const ScenarioReportModal = ({
                                 results,
                                 onClose,
                                 onCommit
                             }: {
    results: { train: PendingTrain, schedule: ScheduleResult }[],
    onClose: () => void,
    onCommit: () => void
}) => {

    if (!results) return null;

    return (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/90 backdrop-blur-sm animate-in fade-in duration-200">
            <div className="bg-[#0f172a] border border-white/10 rounded-2xl w-full max-w-6xl h-[90vh] flex flex-col shadow-2xl overflow-hidden">

                {/* HEADER */}
                <div className="p-6 border-b border-white/10 flex justify-between items-center bg-slate-900">
                    <div>
                        <h2 className="text-2xl font-bold text-white flex items-center gap-3">
                            <Activity className="text-blue-400" /> Validação de Cenário Global
                        </h2>
                        <p className="text-slate-400 text-sm mt-1">Simulação física cruzada de {results.length} comboios.</p>
                    </div>
                    <button onClick={onClose} className="p-2 hover:bg-white/10 rounded-full text-slate-400 hover:text-white transition-colors">
                        <X size={24} />
                    </button>
                </div>

                {/* BODY */}
                <div className="flex-1 overflow-x-auto overflow-y-hidden p-6 bg-[#0b101b]">
                    <div className="flex gap-6 h-full justify-center">

                        {results.map(({ train, schedule }, i) => {
                            const groupedPoints = groupPassages(schedule.passageTimes);

                            // Cálculo de Duração Total (usando dados JÁ realinhados)
                            let totalDurationStr = "--";
                            if (groupedPoints.length > 0) {
                                const first = groupedPoints[0];
                                const last = groupedPoints[groupedPoints.length - 1];
                                // Usamos safeTime para parsear porque as datas já são ISO strings válidas do realinhamento
                                const startT = new Date(first.departureTime || first.arrivalTime).getTime();
                                const endT = new Date(last.arrivalTime || last.departureTime).getTime();
                                if (!isNaN(startT) && !isNaN(endT)) totalDurationStr = formatDuration(endT - startT);
                            }

                            return (
                                <div key={train.id} className="flex-1 min-w-[420px] max-w-[500px] flex flex-col bg-slate-900/40 border border-white/10 rounded-xl overflow-hidden h-full shadow-lg">

                                    {/* CABEÇALHO DO CARD */}
                                    <div className="p-4 bg-white/5 border-b border-white/5">
                                        <div className="flex justify-between items-start mb-3">
                                            <div className="flex flex-col">
                                                <span className="font-mono font-bold text-xl text-white tracking-tight">{train.code}</span>
                                                <span className="text-[10px] text-slate-400 uppercase tracking-widest">{resolveName(train.origin)} → {resolveName(train.destination)}</span>
                                            </div>
                                            {schedule.conflicts.length > 0 ? (
                                                <span className="flex items-center gap-1 text-[10px] font-bold bg-red-500/10 text-red-400 px-2 py-1 rounded border border-red-500/20 uppercase">
                        <AlertOctagon size={12}/> {schedule.conflicts.length} Conflitos
                      </span>
                                            ) : (
                                                <span className="flex items-center gap-1 text-[10px] font-bold bg-emerald-500/10 text-emerald-400 px-2 py-1 rounded border border-emerald-500/20 uppercase">
                        <CheckCircle size={12}/> Validado
                      </span>
                                            )}
                                        </div>

                                        <div className="grid grid-cols-3 gap-2 text-xs bg-black/20 p-2 rounded-lg items-center">
                                            <div>
                                                <span className="text-slate-500 block text-[10px]">Partida (Definida)</span>
                                                <span className="text-white font-mono">{safeTime(train.plannedDeparture)}</span>
                                            </div>
                                            <div className="text-center border-x border-white/5">
                                                <span className="text-slate-500 block text-[10px]">Tempo Total</span>
                                                <span className="text-blue-300 font-mono font-bold flex items-center justify-center gap-1">
                            <TrendingUp size={10}/> {totalDurationStr}
                        </span>
                                            </div>
                                            <div className="text-right">
                                                <span className="text-slate-500 block text-[10px]">Chegada (Estimada)</span>
                                                <span className="text-white font-mono">{safeTime(schedule.estimatedArrival)}</span>
                                            </div>
                                        </div>
                                    </div>

                                    {/* TIMELINE VISUAL */}
                                    <div className="flex-1 overflow-y-auto p-5 custom-scrollbar relative">
                                        <div className="absolute left-[23px] top-6 bottom-6 w-[2px] bg-slate-700/30"></div>

                                        {groupedPoints.map((pt, idx) => {
                                            const isFirst = idx === 0;
                                            const isLast = idx === groupedPoints.length - 1;
                                            const prevPt = idx > 0 ? groupedPoints[idx-1] : null;

                                            // 1. CÁLCULO DE PARAGEM (DWELL TIME)
                                            let stopMs = 0;
                                            if (pt.arrivalTime && pt.departureTime) {
                                                const s = new Date(pt.arrivalTime).getTime();
                                                const e = new Date(pt.departureTime).getTime();
                                                if (!isNaN(s) && !isNaN(e)) stopMs = e - s;
                                            }
                                            const isStop = stopMs > 1000;
                                            const isConflict = pt.isConflict;

                                            // 2. CÁLCULO DE TEMPO DE VIAGEM (RUN TIME)
                                            let travelMs = 0;
                                            if (prevPt && prevPt.departureTime && pt.arrivalTime) {
                                                const depPrev = new Date(prevPt.departureTime).getTime();
                                                const arrCurr = new Date(pt.arrivalTime).getTime();
                                                if (!isNaN(depPrev) && !isNaN(arrCurr)) travelMs = arrCurr - depPrev;
                                            }

                                            const tArr = safeTime(pt.arrivalTime);
                                            const tDep = safeTime(pt.departureTime);

                                            return (
                                                <div key={idx} className="flex gap-4 relative mb-6 group animate-in slide-in-from-bottom-2 duration-300">

                                                    {/* Ícone */}
                                                    <div className={`z-10 w-6 h-6 rounded-full border-2 shrink-0 bg-[#0b101b] flex items-center justify-center transition-all
                            ${isFirst ? 'border-blue-500 text-blue-500' :
                                                        isLast ? 'border-emerald-500 text-emerald-500' :
                                                            isConflict ? 'border-red-500 text-red-500 shadow-red-900/20 shadow-lg' :
                                                                isStop ? 'border-yellow-500 text-yellow-500' :
                                                                    'border-slate-600 text-slate-600'}`}>
                                                        {isConflict ? <AlertTriangle size={10}/> :
                                                            isFirst ? <div className="w-1.5 h-1.5 rounded-full bg-blue-500"/> :
                                                                isLast ? <div className="w-1.5 h-1.5 rounded-full bg-emerald-500"/> :
                                                                    <div className={`w-1.5 h-1.5 rounded-full ${isStop ? 'bg-yellow-500' : 'bg-slate-600'}`}/>}
                                                    </div>

                                                    {/* Conteúdo */}
                                                    <div className="flex-1">
                                                        <div className="flex justify-between items-start">
                                                            <h4 className={`text-sm font-medium ${isConflict ? 'text-red-300' : 'text-slate-200'}`}>
                                                                {pt.locationName}
                                                            </h4>
                                                        </div>

                                                        <div className="text-xs font-mono mt-2 flex flex-col gap-1.5">

                                                            {/* PRIMEIRA ESTAÇÃO */}
                                                            {isFirst && (
                                                                <div className="flex items-center gap-2">
                                                                    <span className="text-blue-400 font-bold w-10">Part:</span>
                                                                    <span className="text-white">{tDep}</span>
                                                                </div>
                                                            )}

                                                            {/* ÚLTIMA ESTAÇÃO */}
                                                            {isLast && (
                                                                <div className="flex flex-col gap-1">
                                                                    <div className="flex items-center gap-2">
                                                                        <span className="text-emerald-400 font-bold w-10">Cheg:</span>
                                                                        <span className="text-white">{tArr}</span>
                                                                    </div>
                                                                    {travelMs > 0 && (
                                                                        <div className="flex items-center gap-1 text-[10px] text-slate-500 pl-12">
                                                                            <Activity size={10}/>
                                                                            <span>Viagem: {formatDuration(travelMs)}</span>
                                                                        </div>
                                                                    )}
                                                                </div>
                                                            )}

                                                            {/* ESTAÇÕES INTERMÉDIAS */}
                                                            {!isFirst && !isLast && (
                                                                <>
                                                                    {/* Chegada + Tempo de Viagem desde anterior */}
                                                                    <div className="flex items-center justify-between pr-2">
                                                                        <div className="flex items-center gap-2">
                                                                            <span className="text-slate-500 w-10">Cheg:</span>
                                                                            <span className="text-slate-300">{tArr}</span>
                                                                        </div>
                                                                        {travelMs > 0 && (
                                                                            <span className="text-[10px] text-slate-500 flex items-center gap-1">
                                                  🏃 {formatDuration(travelMs)}
                                               </span>
                                                                        )}
                                                                    </div>

                                                                    {/* Paragem (Se houver) */}
                                                                    {isStop && (
                                                                        <div className={`flex items-center gap-2 px-2 py-1 rounded border w-fit my-0.5 ml-12
                                               ${isConflict ? 'bg-red-500/10 border-red-500/20 text-red-300' : 'bg-yellow-500/5 border-yellow-500/10 text-yellow-500/80'}`}>
                                                                            <Timer size={10}/>
                                                                            <span className="text-[10px] font-bold">
                                                   {isConflict ? 'Conflito:' : 'Parou:'} {formatDuration(stopMs)}
                                               </span>
                                                                        </div>
                                                                    )}

                                                                    {/* Partida */}
                                                                    <div className="flex items-center gap-2">
                                                                        <span className="text-slate-500 w-10">Part:</span>
                                                                        <span className={isStop ? "text-white font-bold" : "text-slate-200"}>{tDep}</span>
                                                                    </div>
                                                                </>
                                                            )}
                                                        </div>
                                                    </div>
                                                </div>
                                            );
                                        })}
                                    </div>
                                </div>
                            )})}
                    </div>
                </div>

                {/* FOOTER */}
                <div className="p-6 border-t border-white/10 bg-slate-900 flex justify-end gap-3">
                    <button onClick={onClose} className="px-5 py-2.5 rounded-lg text-slate-400 hover:text-white hover:bg-white/5 font-medium text-sm transition-colors">
                        Voltar
                    </button>
                    <button onClick={onCommit} className="px-6 py-2.5 rounded-lg bg-blue-600 hover:bg-blue-500 text-white font-bold text-sm shadow-lg shadow-blue-500/20 flex items-center gap-2 transition-transform hover:scale-105 active:scale-95">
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
    const [loading, setLoading] = useState(true);
    const [simulating, setSimulating] = useState(false);
    const [simulationResults, setSimulationResults] = useState<{ train: PendingTrain, schedule: ScheduleResult }[] | null>(null);
    const navigate = useNavigate();

    useEffect(() => { loadTrains(); }, []);

    const loadTrains = () => {
        setLoading(true);
        schedulerApi.getPendingTrains()
        .then(data => {
            setTrains(data);
            setSelectedIds(new Set(data.map(t => t.id)));
        })
        .catch(err => console.error(err))
        .finally(() => setLoading(false));
    };

    const toggleSelection = (id: string) => {
        const newSet = new Set(selectedIds);
        if (newSet.has(id)) newSet.delete(id); else newSet.add(id);
        setSelectedIds(newSet);
    };

    const handleTimeChange = (id: string, newTime: string) => {
        setTrains(prev => prev.map(t => {
            if (t.id === id) {
                const date = new Date(t.plannedDeparture);
                const [hh, mm] = newTime.split(':');
                date.setHours(parseInt(hh), parseInt(mm));
                return { ...t, plannedDeparture: date.toISOString(), status: 'PENDING' };
            }
            return t;
        }));
    };

    const handleGlobalSimulation = async () => {
        if (selectedIds.size === 0) return alert("Selecione pelo menos um comboio.");
        setSimulating(true);
        const results = [];
        try {
            const selectedTrains = trains.filter(t => selectedIds.has(t.id));
            for (const train of selectedTrains) {
                const rawSchedule = await schedulerApi.computeSchedule(train.id);
                const alignedSchedule = realignSchedule(train, rawSchedule);
                results.push({ train, schedule: alignedSchedule });
            }
            setSimulationResults(results);
        } catch (e) {
            alert("Erro na simulação.");
            console.error(e);
            setSimulating(false);
        } finally {
            setSimulating(false);
        }
    };

    const handleCommitAll = async () => {
        if(!simulationResults) return;
        for(const item of simulationResults) {
            await schedulerApi.commitSchedule(item.train.id);
        }
        setTrains(prev => prev.map(t => {
            if (selectedIds.has(t.id)) {
                return { ...t, status: 'SCHEDULED', conflictCount: 0 };
            }
            return t;
        }));
        setSimulationResults(null);
    };

    const getStatusStyle = (status: string) => {
        switch(status) {
            case 'CONFLICT': return 'bg-[#ef4444]/10 text-[#ef4444] border-[#ef4444]/30 animate-pulse';
            case 'SCHEDULED': return 'bg-[#34d399]/10 text-[#34d399] border-[#34d399]/30 shadow-[0_0_10px_rgba(52,211,153,0.2)]';
            default: return 'bg-slate-700/50 text-slate-400 border-white/10';
        }
    };

    if (loading) return <div className="p-10 text-center text-slate-500">Loading Dashboard...</div>;

    return (
        <div className="h-full w-full bg-[#0b101b] p-8 font-sans overflow-y-auto relative" style={{ backgroundImage: 'radial-gradient(circle at 50% 0%, #1e293b 0%, #0b101b 60%)' }}>

            {simulationResults && <ScenarioReportModal results={simulationResults} onClose={() => setSimulationResults(null)} onCommit={handleCommitAll} />}

            <div className="flex justify-between items-end mb-8 border-b border-white/10 pb-6">
                <div>
                    <h1 className="text-3xl font-bold text-white tracking-tight">Global Dispatch Board</h1>
                    <p className="text-xs text-slate-400 mt-1">Selecione comboios, ajuste horários e valide o cenário global.</p>
                </div>
                <button onClick={handleGlobalSimulation} disabled={simulating} className="flex items-center gap-2 px-6 py-3 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg font-bold shadow-lg transition-all hover:scale-105 active:scale-95 disabled:opacity-50">
                    {simulating ? <Activity className="animate-spin" size={18}/> : <PlayCircle size={18}/>} VALIDAR CENÁRIO ({selectedIds.size})
                </button>
            </div>

            <div className="rounded-xl border border-white/10 bg-slate-900/40 backdrop-blur-md overflow-hidden shadow-2xl">
                <table className="w-full text-left border-collapse">
                    <thead>
                    <tr className="border-b border-white/10 bg-white/5 text-xs uppercase text-slate-400 font-semibold tracking-wider">
                        <th className="p-4 w-10"><CheckSquare size={16} className="text-slate-500"/></th>
                        <th className="p-4 pl-6">Comboio</th>
                        <th className="p-4">Rota</th>
                        <th className="p-4">Horário de Partida</th>
                        <th className="p-4">Status</th>
                        <th className="p-4 text-right pr-6">Detalhe</th>
                    </tr>
                    </thead>
                    <tbody className="divide-y divide-white/5">
                    {trains.map((train) => {
                        const isSelected = selectedIds.has(train.id);
                        const timeStr = new Date(train.plannedDeparture).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', hour12: false });

                        return (
                            <tr key={train.id} className={`transition-all duration-200 ${isSelected ? 'bg-indigo-500/5' : 'hover:bg-white/5'}`}>
                                <td className="p-4 text-center">
                                    <button onClick={() => toggleSelection(train.id)} className="text-slate-400 hover:text-white transition-colors">
                                        {isSelected ? <CheckSquare className="text-indigo-400" /> : <Square />}
                                    </button>
                                </td>
                                <td className="p-4 pl-6">
                                    <div className="flex items-center gap-3">
                                        <TrainFront size={18} className={train.status === 'SCHEDULED' ? "text-emerald-400" : isSelected ? "text-indigo-400" : "text-slate-600"} />
                                        <span className="font-mono font-bold text-white text-md">{train.code}</span>
                                    </div>
                                </td>
                                <td className="p-4 text-sm text-slate-300 flex items-center gap-2">
                                    {resolveName(train.origin)} <ArrowRight size={10} className="text-slate-600"/> {resolveName(train.destination)}
                                </td>
                                <td className="p-4">
                                    <div className="flex items-center gap-2 bg-black/30 border border-white/10 rounded px-2 py-1 w-fit transition-colors group-hover:border-white/30">
                                        <Clock size={14} className="text-slate-500" />
                                        <input type="time" value={timeStr} onChange={(e) => handleTimeChange(train.id, e.target.value)} disabled={train.status === 'SCHEDULED'} className="bg-transparent border-none text-white font-mono text-sm focus:outline-none w-20 disabled:opacity-50"/>
                                    </div>
                                </td>
                                <td className="p-4">
                  <span className={`px-2.5 py-1 rounded text-[10px] font-bold border uppercase tracking-wide flex items-center gap-1.5 w-fit ${getStatusStyle(train.status)}`}>
                    {train.status === 'CONFLICT' && <AlertTriangle size={12} />}
                      {train.status === 'SCHEDULED' && <CheckCircle size={12} />}
                      {train.status}
                  </span>
                                </td>
                                <td className="p-4 text-right pr-6">
                                    <button onClick={() => navigate(`/scheduler/train/${train.id}`)} className="p-2 hover:bg-white/10 rounded text-slate-400 hover:text-white"><ArrowRight size={16} /></button>
                                </td>
                            </tr>
                        )})}
                    </tbody>
                </table>
            </div>
        </div>
    );
}
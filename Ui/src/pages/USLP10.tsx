import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { schedulerApi } from '../modules/scheduler/api';
import { PendingTrain } from '../modules/scheduler/types';
import {
    ArrowRight, AlertTriangle, CalendarClock, Activity,
    TrainFront, MapPin, Search, PlayCircle, CheckSquare, Square, Clock
} from 'lucide-react';

export default function SchedulerList() {
    const [trains, setTrains] = useState<PendingTrain[]>([]);
    const [selectedIds, setSelectedIds] = useState<Set<string>>(new Set());
    const [loading, setLoading] = useState(true);
    const [simulating, setSimulating] = useState(false);
    const navigate = useNavigate();

    useEffect(() => {
        loadTrains();
    }, []);

    const loadTrains = () => {
        setLoading(true);
        schedulerApi.getPendingTrains()
        .then(data => {
            setTrains(data);
            // Por defeito, seleciona todos os pendentes para simulação
            setSelectedIds(new Set(data.map(t => t.id)));
        })
        .catch(err => console.error(err))
        .finally(() => setLoading(false));
    };

    // Toggle Seleção
    const toggleSelection = (id: string) => {
        const newSet = new Set(selectedIds);
        if (newSet.has(id)) newSet.delete(id);
        else newSet.add(id);
        setSelectedIds(newSet);
    };

    // Editar Hora (Simulação Local)
    const handleTimeChange = (id: string, newTime: string) => {
        setTrains(prev => prev.map(t => {
            if (t.id === id) {
                // Manter a data, mudar só a hora
                const date = new Date(t.plannedDeparture);
                const [hh, mm] = newTime.split(':');
                date.setHours(parseInt(hh), parseInt(mm));
                return { ...t, plannedDeparture: date.toISOString(), status: 'PENDING' }; // Reset status ao mudar hora
            }
            return t;
        }));
    };

    // SIMULAÇÃO GLOBAL (BATCH)
    const handleGlobalSimulation = async () => {
        setSimulating(true);

        // Simular delay de processamento e lógica de conflito simples no Frontend (mock visual)
        // Num sistema real, enviarias a lista 'trains' para o endpoint /batch-simulate
        await new Promise(r => setTimeout(r, 1500));

        const updatedTrains = [...trains];

        // Lógica Mockada de Conflito:
        // Se dois comboios selecionados partirem com menos de 10 min de diferença, dá erro.
        const sortedSelection = updatedTrains
        .filter(t => selectedIds.has(t.id))
        .sort((a, b) => new Date(a.plannedDeparture).getTime() - new Date(b.plannedDeparture).getTime());

        for (let i = 0; i < sortedSelection.length - 1; i++) {
            const t1 = sortedSelection[i];
            const t2 = sortedSelection[i+1];

            const timeDiff = (new Date(t2.plannedDeparture).getTime() - new Date(t1.plannedDeparture).getTime()) / 60000;

            if (timeDiff < 15) { // Menos de 15 min de intervalo na mesma linha (simplificação)
                // Marca conflito no segundo comboio
                const index = updatedTrains.findIndex(t => t.id === t2.id);
                if(index !== -1) {
                    updatedTrains[index].status = 'CONFLICT';
                    updatedTrains[index].conflictCount = 1;
                }
            } else {
                // Marca OK
                const index1 = updatedTrains.findIndex(t => t.id === t1.id);
                const index2 = updatedTrains.findIndex(t => t.id === t2.id);
                if(updatedTrains[index1].status !== 'CONFLICT') updatedTrains[index1].status = 'SCHEDULED';
                if(updatedTrains[index2].status !== 'CONFLICT') updatedTrains[index2].status = 'SCHEDULED';
            }
        }

        setTrains(updatedTrains);
        setSimulating(false);
        alert("Cenário validado! Verifique os conflitos assinalados.");
    };

    const getStatusStyle = (status: string) => {
        switch(status) {
            case 'CONFLICT': return 'bg-[#ef4444]/10 text-[#ef4444] border-[#ef4444]/30 animate-pulse';
            case 'SCHEDULED': return 'bg-[#34d399]/10 text-[#34d399] border-[#34d399]/30'; // Verde = Validado
            default: return 'bg-slate-700/50 text-slate-400 border-white/10';
        }
    };

    if (loading) return <div className="p-10 text-center text-slate-500">Loading Dashboard...</div>;

    return (
        <div className="h-full w-full bg-[#0b101b] p-8 font-sans overflow-y-auto relative">

            {/* HEADER & GLOBAL ACTIONS */}
            <div className="flex justify-between items-end mb-8 border-b border-white/10 pb-6">
                <div>
                    <h1 className="text-3xl font-bold text-white tracking-tight">Global Dispatch Board</h1>
                    <p className="text-xs text-slate-400 mt-1">
                        Selecione comboios, ajuste horários e valide o cenário global.
                    </p>
                </div>

                <div className="flex gap-3">
                    <button
                        onClick={handleGlobalSimulation}
                        disabled={simulating}
                        className="flex items-center gap-2 px-6 py-3 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg font-bold shadow-lg shadow-indigo-900/20 transition-all hover:scale-105 active:scale-95 disabled:opacity-50"
                    >
                        {simulating ? <Activity className="animate-spin" size={18}/> : <PlayCircle size={18}/>}
                        VALIDAR CENÁRIO ({selectedIds.size})
                    </button>
                </div>
            </div>

            {/* TABELA INTERATIVA */}
            <div className="rounded-xl border border-white/10 bg-slate-900/40 backdrop-blur-md overflow-hidden shadow-2xl">
                <table className="w-full text-left border-collapse">
                    <thead>
                    <tr className="border-b border-white/10 bg-white/5 text-xs uppercase text-slate-400 font-semibold tracking-wider">
                        <th className="p-4 w-10">
                            <CheckSquare size={16} className="text-slate-500"/>
                        </th>
                        <th className="p-4 pl-6">Comboio</th>
                        <th className="p-4">Rota</th>
                        <th className="p-4">Horário de Partida (Editável)</th>
                        <th className="p-4">Tipo Rota</th>
                        <th className="p-4">Status Simulação</th>
                        <th className="p-4 text-right pr-6">Detalhe</th>
                    </tr>
                    </thead>
                    <tbody className="divide-y divide-white/5">
                    {trains.map((train) => {
                        const isSelected = selectedIds.has(train.id);
                        const timeStr = new Date(train.plannedDeparture).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', hour12: false });

                        return (
                            <tr
                                key={train.id}
                                className={`transition-all duration-200 ${isSelected ? 'bg-indigo-500/5' : 'hover:bg-white/5'}`}
                            >
                                <td className="p-4 text-center">
                                    <button onClick={() => toggleSelection(train.id)} className="text-slate-400 hover:text-white transition-colors">
                                        {isSelected ? <CheckSquare className="text-indigo-400" /> : <Square />}
                                    </button>
                                </td>
                                <td className="p-4 pl-6">
                                    <div className="flex items-center gap-3">
                                        <TrainFront size={18} className={isSelected ? "text-indigo-400" : "text-slate-600"} />
                                        <span className="font-mono font-bold text-white text-md">{train.code}</span>
                                    </div>
                                </td>
                                <td className="p-4 text-sm text-slate-300">
                                    {train.origin} → {train.destination}
                                </td>

                                {/* COLUNA EDITÁVEL DE TEMPO */}
                                <td className="p-4">
                                    <div className="flex items-center gap-2 bg-black/30 border border-white/10 rounded px-2 py-1 w-fit group-hover:border-white/30 transition-colors">
                                        <Clock size={14} className="text-slate-500" />
                                        <input
                                            type="time"
                                            value={timeStr}
                                            onChange={(e) => handleTimeChange(train.id, e.target.value)}
                                            className="bg-transparent border-none text-white font-mono text-sm focus:outline-none w-20"
                                        />
                                    </div>
                                </td>

                                <td className="p-4">
                   <span className={`text-[10px] font-bold px-2 py-1 rounded border uppercase ${train.pathMode === 'MANUAL' ? 'border-purple-500/30 text-purple-400' : 'border-slate-600 text-slate-500'}`}>
                     {train.pathMode}
                   </span>
                                </td>

                                {/* STATUS DINÂMICO */}
                                <td className="p-4">
                  <span className={`px-2.5 py-1 rounded text-[10px] font-bold border uppercase tracking-wide flex items-center gap-1.5 w-fit ${getStatusStyle(train.status)}`}>
                    {train.status === 'CONFLICT' && <AlertTriangle size={12} />}
                      {train.status === 'SCHEDULED' ? 'VALIDATED' : train.status}
                  </span>
                                </td>

                                <td className="p-4 text-right pr-6">
                                    <button
                                        onClick={() => navigate(`/scheduler/train/${train.id}`)}
                                        className="p-2 hover:bg-white/10 rounded text-slate-400 hover:text-white"
                                        title="Ver Detalhe Físico"
                                    >
                                        <ArrowRight size={16} />
                                    </button>
                                </td>
                            </tr>
                        )})}
                    </tbody>
                </table>
            </div>

            <div className="mt-4 p-4 rounded-lg bg-blue-900/20 border border-blue-500/20 flex gap-3 items-start">
                <Activity className="text-blue-400 mt-1" size={18} />
                <div className="text-sm text-slate-300">
                    <strong className="text-blue-300 block mb-1">Como usar o Painel de Controlo Global:</strong>
                    <ol className="list-decimal pl-4 space-y-1 text-xs opacity-80">
                        <li>Selecione os comboios que pretende despachar na caixa à esquerda.</li>
                        <li>Ajuste as horas de partida diretamente na coluna "Horário" para criar espaçamento.</li>
                        <li>Clique em <strong>VALIDAR CENÁRIO</strong>. O sistema irá simular todos os comboios em conjunto.</li>
                        <li>Se houver conflitos (linhas vermelhas), ajuste o horário ou entre no detalhe para mudar a rota (Manual).</li>
                    </ol>
                </div>
            </div>
        </div>
    );
}
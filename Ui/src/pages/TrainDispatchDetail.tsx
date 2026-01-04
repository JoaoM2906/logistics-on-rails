import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { schedulerApi } from '../modules/scheduler/api';
import { TrainContext, PathResult, ScheduleResult, PathSegment } from '../modules/scheduler/types';
import { MOCK_STATIONS, MOCK_LINES, Station } from '../modules/dashboard/mapData';
import {
  ArrowLeft, Play, GitBranch,
  Activity, Clock, Zap, Weight, TrainFront, Plus, Trash2, MapPin, Terminal, AlignJustify
} from 'lucide-react';

// --- HELPER: Traduz "Fac-50" para "Leixões" ---
const resolveNodeName = (nodeStr: string): string => {
  // Se vier "Fac-50", extrai o "50"
  const id = nodeStr.replace("Fac-", "");
  // Procura no mapData
  const station = MOCK_STATIONS.find(s => s.id === id);
  return station ? station.name : nodeStr;
};

// --- HELPER: Projeção GPS -> SVG ---
const projectGPS = (lon: number, lat: number) => {
  const minLon = -8.9, maxLon = -8.4;
  const minLat = 41.1, maxLat = 42.1;

  let x = ((lon - minLon) / (maxLon - minLon)) * 100;
  let y = 100 - ((lat - minLat) / (maxLat - minLat)) * 100;

  return {
    x: Math.max(5, Math.min(95, x)),
    y: Math.max(5, Math.min(95, y))
  };
};

export default function TrainDispatchDetail() {
  const { trainId } = useParams();
  const navigate = useNavigate();

  // --- STATES ---
  const [context, setContext] = useState<TrainContext | null>(null);
  const [pathResult, setPathResult] = useState<PathResult | null>(null);
  const [schedule, setSchedule] = useState<ScheduleResult | null>(null);

  const [pathMode, setPathMode] = useState<'AUTO' | 'MANUAL'>('AUTO');
  const [manualSegments, setManualSegments] = useState<PathSegment[]>([]);

  const [nextStartId, setNextStartId] = useState<string>('');
  const [selectedEndId, setSelectedEndId] = useState<string>('');

  const [logs, setLogs] = useState<string[]>([]);
  const addLog = (msg: string) => setLogs(prev => [`[${new Date().toLocaleTimeString()}] ${msg}`, ...prev]);

  const [isLoadingContext, setIsLoadingContext] = useState(true);
  const [isComputingPath, setIsComputingPath] = useState(false);
  const [isSimulating, setIsSimulating] = useState(false);

  // 1. CARREGAR
  useEffect(() => {
    if (!trainId) return;
    addLog(`Loading Train ${trainId}...`);

    schedulerApi.getTrainContext(trainId)
    .then(data => {
      setContext(data);
      addLog("Context Loaded.");
      // Tenta mapear a origem
      const start = MOCK_STATIONS.find(s => s.name.toLowerCase().includes(data.origin.toLowerCase()))
          || MOCK_STATIONS.find(s => s.id === "50");
      setNextStartId(start?.id || '');
    })
    .catch((err) => addLog(`ERROR: ${err.message}`))
    .finally(() => setIsLoadingContext(false));
  }, [trainId]);

  // 2. AUTO PATH
  const handleComputePath = async () => {
    if (!trainId) return;
    setIsComputingPath(true);
    setSchedule(null);
    addLog("Computing Auto Path...");

    try {
      const res = await schedulerApi.computeAutoPath(trainId);
      setPathResult(res);
      addLog(`Auto Path found: ${res.segments.length} segments (Raw).`);
    } catch (e: any) {
      addLog(`ERROR Path: ${e.message}`);
    } finally {
      setIsComputingPath(false);
    }
  };

  // 3. MANUAL SEGMENT
  const handleAddManualSegment = () => {
    if (!nextStartId || !selectedEndId) return;

    const start = MOCK_STATIONS.find(s => s.id === nextStartId)!;
    const end = MOCK_STATIONS.find(s => s.id === selectedEndId)!;

    const dist = Math.sqrt(Math.pow(start.coordinates[0] - end.coordinates[0], 2) +
        Math.pow(start.coordinates[1] - end.coordinates[1], 2)) * 100;

    const newSeg: PathSegment = {
      sequence: manualSegments.length + 1,
      fromNode: start.name,
      toNode: end.name,
      distanceKm: Math.round(dist * 10) / 10,
      lineType: 'SINGLE'
    };

    const updated = [...manualSegments, newSeg];
    setManualSegments(updated);
    setNextStartId(selectedEndId);
    setSelectedEndId('');
    setPathResult({ isValid: true, segments: updated });
    addLog(`Added: ${start.name} -> ${end.name}`);
  };

  const handleResetManual = () => {
    setManualSegments([]);
    setPathResult(null);
    if(context) {
      const start = MOCK_STATIONS.find(s => s.name.toLowerCase().includes(context.origin.toLowerCase()));
      setNextStartId(start?.id || '50');
    }
    addLog("Manual reset.");
  };

  // 4. SIMULATION
  const handleComputeSchedule = async () => {
    if (!trainId) return;
    addLog("Simulating Physics...");
    setIsSimulating(true);
    try {
      const res = await schedulerApi.computeSchedule(trainId);
      setSchedule(res);
      addLog("Simulation Success.");
    } catch (e: any) {
      addLog(`ERROR Sim: ${e.message}`);
    } finally {
      setIsSimulating(false);
    }
  };

  // --- MAPA VISUAL ---
  const RouteMap = () => {
    const activeLines: JSX.Element[] = [];

    if (pathResult && pathResult.segments.length > 0) {
      // Filtra duplicados para não desenhar a mesma linha 2x
      const drawnPairs = new Set<string>();

      pathResult.segments.forEach(seg => {
        // Resolve Nomes Reais
        const name1 = resolveNodeName(seg.fromNode);
        const name2 = resolveNodeName(seg.toNode);

        const s1 = MOCK_STATIONS.find(s => s.name === name1);
        const s2 = MOCK_STATIONS.find(s => s.name === name2);

        const pairKey = `${name1}-${name2}`;

        if (s1 && s2 && !drawnPairs.has(pairKey)) {
          drawnPairs.add(pairKey);
          const p1 = projectGPS(s1.coordinates[0], s1.coordinates[1]);
          const p2 = projectGPS(s2.coordinates[0], s2.coordinates[1]);
          activeLines.push(
              <line key={pairKey} x1={p1.x} y1={p1.y} x2={p2.x} y2={p2.y} stroke="#34d399" strokeWidth="2" strokeLinecap="round" className="drop-shadow-[0_0_5px_#34d399]" />
          );
        }
      });
    }

    return (
        <div className="relative w-full h-[300px] bg-[#0f172a] rounded-lg border border-white/10 overflow-hidden shadow-inner group">
          <svg viewBox="0 0 100 100" className="w-full h-full absolute top-0 left-0 pointer-events-none">
            {/* Linhas de Fundo */}
            {MOCK_LINES.map(line => (
                <polyline
                    key={line.id}
                    points={line.stations.map(sid => {
                      const st = MOCK_STATIONS.find(s => s.id === sid);
                      if(!st) return "0,0";
                      const p = projectGPS(st.coordinates[0], st.coordinates[1]);
                      return `${p.x},${p.y}`;
                    }).join(" ")}
                    fill="none"
                    stroke="#334155"
                    strokeWidth="1"
                    opacity="0.5"
                />
            ))}
            {activeLines}
          </svg>

          {MOCK_STATIONS.map(st => {
            const pos = projectGPS(st.coordinates[0], st.coordinates[1]);
            const isActive = (st.id === nextStartId) || manualSegments.some(s => s.fromNode === st.name || s.toNode === st.name);

            return (
                <div
                    key={st.id}
                    className={`absolute -translate-x-1/2 -translate-y-1/2 transition-all duration-300 flex items-center justify-center
                 ${isActive ? 'z-10 scale-125' : 'z-0 opacity-60'}
               `}
                    style={{ left: `${pos.x}%`, top: `${pos.y}%` }}
                    title={st.name}
                >
                  <div className={`rounded-full transition-all ${st.type === 'hub' ? 'w-2.5 h-2.5' : 'w-1.5 h-1.5'} 
                  ${isActive ? 'bg-[#34d399] shadow-[0_0_8px_#34d399]' : 'bg-slate-500'}`}
                  />
                  {isActive && <span className="absolute top-3 text-[8px] bg-black/50 text-white px-1 rounded whitespace-nowrap">{st.name}</span>}
                </div>
            );
          })}
        </div>
    );
  };

  // --- HELPER: Renderizar Lista Limpa (Sem duplicados de linha dupla) ---
  const renderCleanPathList = () => {
    if (!pathResult) return null;

    // AGRUPAR SEGMENTOS CONSECUTIVOS IGUAIS (LINHAS DUPLAS)
    const groupedSegments = pathResult.segments.reduce((acc: any[], curr) => {
      const fromName = resolveNodeName(curr.fromNode);
      const toName = resolveNodeName(curr.toNode);

      const last = acc[acc.length - 1];

      // Se for igual ao anterior, incrementa contador
      if (last && last.from === fromName && last.to === toName) {
        last.count++;
        last.distance += curr.distanceKm; // Opcional: ou mantém a mesma distância
      } else {
        acc.push({
          from: fromName,
          to: toName,
          distance: curr.distanceKm,
          count: 1,
          lineType: curr.lineType
        });
      }
      return acc;
    }, []);

    return (
        <div className="max-h-[200px] overflow-y-auto custom-scrollbar border-t border-white/5 pt-2 space-y-1">
          {groupedSegments.map((seg, i) => (
              <div key={i} className="flex justify-between items-center text-xs py-2 px-3 bg-white/5 rounded border border-white/5 text-slate-300">
                <div className="flex flex-col">
              <span className="font-medium text-white flex items-center gap-2">
                {i + 1}. {seg.from} <ArrowLeft size={10} className="rotate-180 text-slate-500"/> {seg.to}
              </span>
                  <span className="text-[10px] text-slate-500">{seg.distance.toFixed(2)} km</span>
                </div>

                <div className="flex gap-2">
                  {seg.count > 1 && (
                      <span className="text-[9px] bg-blue-500/20 text-blue-300 px-1.5 py-0.5 rounded border border-blue-500/30 font-bold" title="Double Track / Multiple Segments">
                  x{seg.count} Tracks
                </span>
                  )}
                  <span className={`text-[9px] px-1.5 py-0.5 rounded border uppercase ${seg.lineType === 'SINGLE' ? 'border-red-500/30 text-red-400' : 'border-green-500/30 text-green-400'}`}>
                {seg.lineType || 'LINE'}
              </span>
                </div>
              </div>
          ))}
        </div>
    );
  };

  // Helper para Dropdown
  const getValidNeighbors = (currentId: string) => {
    const neighbors = new Set<string>();
    MOCK_LINES.forEach(line => {
      const idx = line.stations.indexOf(currentId);
      if (idx !== -1) {
        if (idx > 0) neighbors.add(line.stations[idx - 1]);
        if (idx < line.stations.length - 1) neighbors.add(line.stations[idx + 1]);
      }
    });
    return MOCK_STATIONS.filter(s => neighbors.has(s.id));
  };

  if (isLoadingContext) return <div className="p-10 text-center text-slate-500">Loading Context...</div>;

  return (
      <div className="h-full bg-[#0b101b] text-white p-6 overflow-y-auto relative font-sans">

        {/* HEADER */}
        <div className="flex items-center gap-6 border-b border-white/10 pb-6 mb-6">
          <button onClick={() => navigate('/scheduler')} className="p-3 bg-white/5 hover:bg-white/10 rounded-full"><ArrowLeft size={20} /></button>
          <div>
            <h1 className="text-3xl font-bold">{context?.code}</h1>
            <p className="text-slate-400 text-sm">{context?.origin} → {context?.destination}</p>
          </div>
        </div>

        <div className="grid grid-cols-12 gap-6">

          {/* --- LEFT COL --- */}
          <div className="col-span-5 flex flex-col gap-4">
            <div className="bg-slate-900/40 border border-white/10 rounded-xl p-6 shadow-xl">
              <h3 className="font-semibold mb-4 flex items-center gap-2 text-white"><GitBranch size={18} className="text-blue-400"/> Route Definition</h3>

              {/* TOGGLE */}
              <div className="flex bg-slate-800/50 p-1 rounded-lg border border-white/5 mb-4">
                <button onClick={() => setPathMode('AUTO')} className={`flex-1 py-2 text-xs font-bold rounded ${pathMode === 'AUTO' ? 'bg-blue-600 text-white' : 'text-slate-500'}`}>AUTO</button>
                <button onClick={() => { setPathMode('MANUAL'); handleResetManual(); }} className={`flex-1 py-2 text-xs font-bold rounded ${pathMode === 'MANUAL' ? 'bg-blue-600 text-white' : 'text-slate-500'}`}>MANUAL</button>
              </div>

              {pathMode === 'AUTO' ? (
                  <button onClick={handleComputePath} disabled={isComputingPath} className="w-full py-3 bg-blue-600 hover:bg-blue-500 text-white rounded font-bold text-sm flex items-center justify-center gap-2 mb-4">
                    {isComputingPath ? <Activity className="animate-spin" size={16}/> : <Zap size={16}/>} Compute Auto Path
                  </button>
              ) : (
                  <div className="bg-slate-800/30 p-3 rounded border border-white/5 mb-4 space-y-3">
                    <div className="flex items-center gap-2 text-sm">
                      <span className="text-slate-400 w-12">From:</span>
                      <span className="font-bold text-white bg-slate-700 px-2 py-1 rounded w-full truncate">
                     {MOCK_STATIONS.find(s => s.id === nextStartId)?.name || "?"}
                   </span>
                    </div>
                    <div className="flex items-center gap-2 text-sm">
                      <span className="text-slate-400 w-12">To:</span>
                      <select
                          className="bg-slate-900 border border-white/20 rounded px-2 py-1 w-full text-white"
                          value={selectedEndId}
                          onChange={(e) => setSelectedEndId(e.target.value)}
                      >
                        <option value="">Select Next Station...</option>
                        {getValidNeighbors(nextStartId).map(s => (
                            <option key={s.id} value={s.id}>{s.name}</option>
                        ))}
                      </select>
                    </div>
                    <button onClick={handleAddManualSegment} className="w-full py-2 bg-blue-600/20 text-blue-400 border border-blue-600/50 hover:bg-blue-600/30 rounded text-xs font-bold flex items-center justify-center gap-1">
                      <Plus size={14}/> Add Segment
                    </button>
                  </div>
              )}

              <div className="mb-4"><RouteMap /></div>

              {/* LISTA LIMPA (RENDERIZADA COM O HELPER) */}
              {renderCleanPathList()}
            </div>
          </div>

          {/* --- RIGHT COL --- */}
          <div className="col-span-7 flex flex-col gap-4">
            <div className="flex justify-between items-center bg-slate-900/40 border border-white/10 p-5 rounded-xl">
              <div><h3 className="font-semibold">Physics Simulation</h3></div>
              <button onClick={handleComputeSchedule} disabled={isSimulating} className="px-6 py-2 bg-[#facc15] text-black font-bold rounded shadow hover:bg-yellow-400 transition-colors flex items-center gap-2">
                {isSimulating ? <Activity className="animate-spin" size={16}/> : <Play size={16}/>} RUN SIMULATION
              </button>
            </div>

            {schedule && (
                <div className="bg-slate-900/40 border border-white/10 rounded-xl overflow-hidden shadow-lg animate-in slide-in-from-bottom-4">
                  <div className="max-h-[400px] overflow-y-auto custom-scrollbar">
                    <table className="w-full text-sm text-left">
                      <thead className="bg-white/5 text-slate-400 font-semibold sticky top-0 backdrop-blur-md">
                      <tr><th className="p-4">Location</th><th className="p-4">Time</th><th className="p-4">Type</th></tr>
                      </thead>
                      <tbody className="divide-y divide-white/5 text-slate-300">
                      {schedule.passageTimes.map((pt, i) => (
                          <tr key={i} className="hover:bg-white/5">
                            {/* Aqui também traduzimos o Fac-50 para Leixões na tabela final */}
                            <td className="p-4 text-white">{resolveNodeName(pt.locationName)}</td>
                            <td className="p-4 font-mono text-blue-300">{pt.arrivalTime}</td>
                            <td className="p-4"><span className="bg-slate-800 px-2 py-1 rounded text-xs">{pt.type}</span></td>
                          </tr>
                      ))}
                      </tbody>
                    </table>
                  </div>
                </div>
            )}

            <div className="mt-auto bg-black/80 border border-white/10 rounded-lg p-3 font-mono text-[10px] text-green-400 h-[120px] overflow-y-auto shadow-inner">
              <div className="flex items-center gap-2 border-b border-white/10 pb-1 mb-2 text-slate-500 font-bold uppercase"><Terminal size={12}/> Logs</div>
              {logs.map((log, i) => <div key={i}>{log}</div>)}
            </div>
          </div>

        </div>
      </div>
  );
}
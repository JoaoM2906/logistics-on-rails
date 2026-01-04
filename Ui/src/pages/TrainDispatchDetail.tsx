import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ComposableMap, Geographies, Geography, Marker, Line, ZoomableGroup } from "react-simple-maps";
import { schedulerApi } from '../modules/scheduler/api';
import { TrainContext, PathResult, ScheduleResult, PathSegment } from '../modules/scheduler/types';
import { MOCK_STATIONS, MOCK_LINES } from '../modules/dashboard/mapData';
import {
  ArrowLeft, Play, GitBranch,
  Activity, Plus as PlusIcon, Minus as MinusIcon, RotateCcw, ArrowDown, Terminal, Timer, MapPin, Clock,
  Zap
} from 'lucide-react';

const GEO_URL = "/portugal-districts.json";

// --- HELPER 1: TRADUTOR DE NOMES ---
const resolveNodeName = (nodeStr: string): string => {
  if (!nodeStr) return "";
  const id = nodeStr.replace(/\D/g, "");
  const station = MOCK_STATIONS.find(s => s.id === id);
  return station ? station.name : "";
};

// --- HELPER 2: FORMATAÇÃO DE HORAS (À PROVA DE BALA) ---
const safeTime = (val: string) => {
  if (!val) return "--:--:--";

  // 1. Tenta criar data oficial
  const d = new Date(val);
  if (!isNaN(d.getTime())) {
    return d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
  }

  // 2. Se falhar (ex: vem só "14:30:00"), assume que já é uma hora e limpa milissegundos se houver
  if (val.includes(':')) {
    return val.split('.')[0]; // Remove .000 se existir
  }

  return val; // Devolve o que vier em último caso
};

// --- HELPER 3: CÁLCULO DE DURAÇÃO ---
const getDuration = (start: string, end: string) => {
  if (!start || !end) return null;

  // Tenta parsing de data completa
  let s = new Date(start).getTime();
  let e = new Date(end).getTime();

  // Fallback: Se forem apenas horas (HH:MM:SS), criar data fictícia hoje
  if (isNaN(s) || isNaN(e)) {
    const today = new Date().toISOString().split('T')[0];
    s = new Date(`${today}T${start}`).getTime();
    e = new Date(`${today}T${end}`).getTime();
  }

  if (isNaN(s) || isNaN(e)) return null;

  const ms = e - s;
  if (ms < 1000) return null;

  const sec = Math.floor(ms / 1000);
  if (sec < 60) return `${sec}s`;
  const min = Math.floor(sec / 60);
  return `${min}m ${sec % 60}s`;
};

// --- ALGORITMO DE LIMPEZA E AGRUPAMENTO ---
const processSchedule = (rawList: any[]) => {
  if (!rawList) return [];
  const cleaned: any[] = [];

  rawList.forEach(pt => {
    const realName = resolveNodeName(pt.locationName);
    if (!realName) return;

    const last = cleaned[cleaned.length - 1];

    // Se é a mesma estação, fazemos MERGE inteligente
    if (last && last.locationName === realName) {
      // Mantém a arrivalTime mais antiga (Entrada na estação)
      // Atualiza a departureTime para a mais recente (Saída da estação)
      last.departureTime = pt.departureTime;

      // Se este evento for STOP/WAIT, ganha prioridade visual sobre PASS
      if (['STOP', 'WAIT', 'ARRIVE'].includes(pt.type)) {
        last.type = pt.type;
      }
    } else {
      // Nova estação: cria entrada
      cleaned.push({
        ...pt,
        locationName: realName,
        // Garante que temos dados iniciais
        arrivalTime: pt.arrivalTime || pt.departureTime,
        departureTime: pt.departureTime || pt.arrivalTime
      });
    }
  });
  return cleaned;
};

// Map Helpers
const getStationIdByName = (name: string) => MOCK_STATIONS.find(s => s.name === name)?.id;
const getCoords = (id: string) => MOCK_STATIONS.find(s => s.id === id)?.coordinates;

export default function TrainDispatchDetail() {
  const { trainId } = useParams();
  const navigate = useNavigate();

  // States
  const [context, setContext] = useState<TrainContext | null>(null);
  const [pathResult, setPathResult] = useState<PathResult | null>(null);
  const [schedule, setSchedule] = useState<ScheduleResult | null>(null);
  const [pathMode, setPathMode] = useState<'AUTO' | 'MANUAL'>('AUTO');
  const [manualSegments, setManualSegments] = useState<PathSegment[]>([]);
  const [nextStartId, setNextStartId] = useState<string>('');
  const [selectedEndId, setSelectedEndId] = useState<string>('');

  // UI
  const [logs, setLogs] = useState<string[]>([]);
  const [isComputingPath, setIsComputingPath] = useState(false);
  const [isSimulating, setIsSimulating] = useState(false);
  const [position, setPosition] = useState({ coordinates: [-8.6, 41.5], zoom: 8 });

  const addLog = (msg: string) => setLogs(prev => [`[${new Date().toLocaleTimeString()}] ${msg}`, ...prev]);

  useEffect(() => {
    if (!trainId) return;
    setPathResult(null); setSchedule(null); setManualSegments([]); setLogs([]);
    setPosition({ coordinates: [-8.6, 41.5], zoom: 8 });

    schedulerApi.getTrainContext(trainId)
    .then(data => {
      setContext(data);
      const startSt = MOCK_STATIONS.find(s => s.name.toLowerCase().includes(data.origin.toLowerCase()))
          || MOCK_STATIONS.find(s => s.id === "50");
      setNextStartId(startSt?.id || '');
      addLog("Context Loaded.");
    })
    .catch((err) => addLog(`ERROR: ${err.message}`));
  }, [trainId]);

  const handleComputePath = async () => {
    if (!trainId) return;
    setIsComputingPath(true); setSchedule(null);
    addLog("Computing Auto Path...");
    try {
      const res = await schedulerApi.computeAutoPath(trainId);
      setPathResult(res);
      addLog(`Path Raw: ${res.segments.length} segments.`);
    } catch (e: any) { addLog(`ERROR Path: ${e.message}`); }
    finally { setIsComputingPath(false); }
  };

  const handleAddManualSegment = () => {
    if (!nextStartId || !selectedEndId) return;
    const start = MOCK_STATIONS.find(s => s.id === nextStartId)!;
    const end = MOCK_STATIONS.find(s => s.id === selectedEndId)!;
    const dist = Math.sqrt(Math.pow(start.coordinates[0] - end.coordinates[0], 2) + Math.pow(start.coordinates[1] - end.coordinates[1], 2)) * 100;
    const newSeg: PathSegment = { sequence: manualSegments.length + 1, fromNode: start.name, toNode: end.name, distanceKm: Math.round(dist * 10) / 10, lineType: 'SINGLE' };
    const updated = [...manualSegments, newSeg];
    setManualSegments(updated);
    setNextStartId(selectedEndId); setSelectedEndId('');
    setPathResult({ isValid: true, segments: updated });
  };

  const handleResetManual = () => {
    setManualSegments([]); setPathResult(null);
    if(context) {
      const startSt = MOCK_STATIONS.find(s => s.name.toLowerCase().includes(context.origin.toLowerCase()));
      setNextStartId(startSt?.id || '50');
    }
  };

  const handleComputeSchedule = async () => {
    if (!trainId) return;
    setIsSimulating(true);
    try {
      const res = await schedulerApi.computeSchedule(trainId);
      setSchedule(res);
      addLog("Simulation Success.");
    } catch (e: any) { addLog(`ERROR Sim: ${e.message}`); }
    finally { setIsSimulating(false); }
  };

  const handleZoomIn = () => setPosition((pos) => ({ ...pos, zoom: Math.min(pos.zoom * 1.5, 20) }));
  const handleZoomOut = () => setPosition((pos) => ({ ...pos, zoom: Math.max(pos.zoom / 1.5, 1) }));
  const handleResetMap = () => setPosition({ coordinates: [-8.6, 41.5], zoom: 8 });
  const handleMoveEnd = (position: { coordinates: [number, number]; zoom: number }) => setPosition(position);

  const renderCleanPathList = () => {
    if (!pathResult) return null;
    const grouped = pathResult.segments.reduce((acc: any[], curr) => {
      const from = resolveNodeName(curr.fromNode) || curr.fromNode;
      const to = resolveNodeName(curr.toNode) || curr.toNode;
      const last = acc[acc.length - 1];
      if (last && last.from === from && last.to === to) last.count++;
      else acc.push({ from, to, dist: curr.distanceKm, count: 1 });
      return acc;
    }, []);

    return (
        <div className="max-h-[200px] overflow-y-auto custom-scrollbar border-t border-white/5 pt-2 space-y-1">
          {grouped.map((seg, i) => (
              <div key={i} className="flex justify-between items-center text-xs py-2 px-3 bg-white/5 rounded border border-white/5 text-slate-300">
            <span className="font-medium text-white flex items-center gap-2">
               {i + 1}. {seg.from} <ArrowDown size={10} className="-rotate-90 text-slate-500"/> {seg.to}
            </span>
                <div className="flex gap-2">
                  {seg.count > 1 && <span className="text-[9px] bg-blue-500/20 text-blue-300 px-1.5 py-0.5 rounded border border-blue-500/30 font-bold">x{seg.count} Tracks</span>}
                  <span className="text-slate-500">{seg.dist.toFixed(1)} km</span>
                </div>
              </div>
          ))}
        </div>
    );
  };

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

  if (!context) return <div className="p-10 text-center text-slate-500">Loading...</div>;

  const displaySchedule = schedule ? processSchedule(schedule.passageTimes) : [];

  return (
      <div className="h-full bg-[#0b101b] text-white p-6 overflow-y-auto relative font-sans">
        <div className="flex items-center gap-6 border-b border-white/10 pb-6 mb-6">
          <button onClick={() => navigate('/scheduler')} className="p-3 bg-white/5 hover:bg-white/10 rounded-full"><ArrowLeft size={20} /></button>
          <div>
            <h1 className="text-3xl font-bold">{context?.code}</h1>
            <p className="text-slate-400 text-sm">{context?.origin} → {context?.destination}</p>
          </div>
        </div>

        <div className="grid grid-cols-12 gap-6">
          {/* ESQUERDA: Mapa e Definição */}
          <div className="col-span-5 flex flex-col gap-4">
            <div className="bg-slate-900/40 border border-white/10 rounded-xl p-6 shadow-xl">
              <h3 className="font-semibold mb-4 flex items-center gap-2 text-white"><GitBranch size={18} className="text-blue-400"/> Route Definition</h3>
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
                     {resolveNodeName("Fac-"+(nextStartId || "50")) || nextStartId}
                   </span>
                    </div>
                    <div className="flex items-center gap-2 text-sm">
                      <span className="text-slate-400 w-12">To:</span>
                      <select className="bg-slate-900 border border-white/20 rounded px-2 py-1 w-full text-white" value={selectedEndId} onChange={(e) => setSelectedEndId(e.target.value)}>
                        <option value="">Select Next Station...</option>
                        {getValidNeighbors(nextStartId).map(s => <option key={s.id} value={s.id}>{s.name}</option>)}
                      </select>
                    </div>
                    <button onClick={handleAddManualSegment} className="w-full py-2 bg-blue-600/20 text-blue-400 border border-blue-600/50 hover:bg-blue-600/30 rounded text-xs font-bold flex items-center justify-center gap-1"><PlusIcon size={14}/> Add Segment</button>
                  </div>
              )}

              <div className="relative w-full h-[350px] bg-[#0f172a] rounded-lg border border-white/10 overflow-hidden shadow-inner group">
                <div className="absolute top-4 right-4 flex flex-col gap-2 z-50">
                  <button onClick={handleZoomIn} className="p-2 bg-slate-800 text-white rounded border border-slate-600 hover:bg-slate-700 shadow-lg"><PlusIcon size={16} /></button>
                  <button onClick={handleZoomOut} className="p-2 bg-slate-800 text-white rounded border border-slate-600 hover:bg-slate-700 shadow-lg"><MinusIcon size={16} /></button>
                  <button onClick={handleResetMap} className="p-2 bg-slate-800 text-white rounded border border-slate-600 hover:bg-slate-700 shadow-lg"><RotateCcw size={16} /></button>
                </div>
                <ComposableMap projection="geoAzimuthalEqualArea" projectionConfig={{ rotate: [8.0, -39.5, 0], scale: 4200 }} className="w-full h-full">
                  <ZoomableGroup zoom={position.zoom} center={position.coordinates as [number, number]} onMoveEnd={handleMoveEnd} maxZoom={20}>
                    <Geographies geography={GEO_URL}>
                      {({ geographies }) => geographies.map((geo) => (
                          <Geography key={geo.rsmKey} geography={geo} style={{ default: { fill: "#1e293b", stroke: "#0f172a", strokeWidth: 0.5/position.zoom, outline: "none" }, hover: { fill: "#334155", stroke: "#475569", strokeWidth: 1/position.zoom, outline: "none" }, pressed: { fill: "#1e293b", outline: "none" }}}/>
                      ))}
                    </Geographies>
                    {pathResult && pathResult.segments.map((seg, i) => {
                      const s1 = getCoords(getStationIdByName(resolveNodeName(seg.fromNode)) || "");
                      const s2 = getCoords(getStationIdByName(resolveNodeName(seg.toNode)) || "");
                      return s1 && s2 ? <Line key={i} from={s1} to={s2} stroke="#34d399" strokeWidth={3/position.zoom} strokeLinecap="round" style={{ filter: "drop-shadow(0px 0px 4px #34d399)" }} /> : null;
                    })}
                    {MOCK_STATIONS.map((st) => {
                      const active = (st.id === nextStartId) || (pathResult?.segments.some(s => resolveNodeName(s.fromNode) === st.name || resolveNodeName(s.toNode) === st.name));
                      if (!active && position.zoom < 3 && st.type !== 'hub') return null;
                      return <Marker key={st.id} coordinates={st.coordinates}><circle r={(active ? 4 : 2)/position.zoom} fill={active ? '#34d399' : '#64748B'} stroke="#0f172a" strokeWidth={0.5/position.zoom}/>{active && <text textAnchor="middle" y={-8/position.zoom} style={{ fill: '#fff', fontSize: `${10/position.zoom}px` }}>{st.name}</text>}</Marker>
                    })}
                  </ZoomableGroup>
                </ComposableMap>
              </div>
              {renderCleanPathList()}
            </div>
          </div>

          {/* DIREITA: Tabela de Horários Limpa */}
          <div className="col-span-7 flex flex-col gap-4">
            <div className="flex justify-between items-center bg-slate-900/40 border border-white/10 p-5 rounded-xl">
              <div><h3 className="font-semibold">Physics Simulation</h3></div>
              <button onClick={handleComputeSchedule} disabled={isSimulating} className="px-6 py-2 bg-[#facc15] text-black font-bold rounded shadow hover:bg-yellow-400 transition-colors flex items-center gap-2">
                {isSimulating ? <Activity className="animate-spin" size={16}/> : <Play size={16}/>} RUN SIMULATION
              </button>
            </div>

            {/* TABELA DE RESULTADOS FINAL */}
            {schedule && (
                <div className="bg-slate-900/40 border border-white/10 rounded-xl overflow-hidden shadow-lg animate-in slide-in-from-bottom-4">
                  <div className="max-h-[400px] overflow-y-auto custom-scrollbar">
                    <table className="w-full text-sm text-left">
                      <thead className="bg-white/5 text-slate-400 font-semibold sticky top-0 backdrop-blur-md">
                      <tr><th className="p-4 pl-6">Location</th><th className="p-4">Arrival ➝ Departure</th><th className="p-4 text-right pr-6">Status</th></tr>
                      </thead>
                      <tbody className="divide-y divide-white/5 text-slate-300">
                      {displaySchedule.length === 0 ? (
                          <tr><td colSpan={3} className="p-8 text-center text-slate-500">No valid station data found. Check route configuration.</td></tr>
                      ) : (
                          displaySchedule.map((pt, i) => {
                            const durationStr = getDuration(pt.arrivalTime, pt.departureTime);
                            const isStop = durationStr !== null;

                            return (
                                <tr key={i} className={`hover:bg-white/5 ${pt.type === 'WAIT' ? 'bg-red-500/5' : ''}`}>
                                  <td className="p-4 pl-6">
                                    <div className="flex items-center gap-2">
                                      <MapPin size={14} className={pt.type === 'ARRIVE' ? 'text-emerald-500' : 'text-slate-500'}/>
                                      <span className={`font-medium ${pt.type === 'WAIT' ? 'text-red-300' : 'text-white'}`}>
                                              {pt.locationName}
                                          </span>
                                    </div>
                                  </td>
                                  <td className="p-4 font-mono text-blue-300">
                                    <div className="flex items-center gap-2">
                                      <span>{safeTime(pt.arrivalTime)}</span>
                                      <span className="text-slate-600">➝</span>
                                      <span>{safeTime(pt.departureTime)}</span>
                                    </div>
                                    {/* Só mostra duração se realmente parou */}
                                    {isStop && (
                                        <span className={`text-[10px] flex items-center gap-1 mt-1 ${pt.type === 'WAIT' ? 'text-red-400' : 'text-yellow-500'}`}>
                                              <Timer size={10}/> {pt.type === 'WAIT' ? 'Delay:' : 'Stop:'} {durationStr}
                                          </span>
                                    )}
                                  </td>
                                  <td className="p-4 text-right pr-6">
                                      <span className={`px-2 py-1 rounded text-[10px] font-bold uppercase border 
                                          ${pt.type === 'WAIT' ? 'bg-red-500/10 text-red-400 border-red-500/20' :
                                          pt.type === 'ARRIVE' ? 'bg-emerald-500/10 text-emerald-400 border-emerald-500/20' :
                                              'bg-slate-800 text-slate-500 border-white/5'}`}>
                                          {pt.type}
                                      </span>
                                  </td>
                                </tr>
                            );
                          })
                      )}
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
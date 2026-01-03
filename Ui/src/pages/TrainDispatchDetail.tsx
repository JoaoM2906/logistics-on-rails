import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { schedulerApi } from '../modules/scheduler/api';
import { TrainContext, PathResult, ScheduleResult } from '../modules/scheduler/types';
import { ArrowLeft, Save, Play, GitBranch, AlertOctagon } from 'lucide-react';

export default function TrainDispatchDetail() {
  const {trainId} = useParams();
  const navigate = useNavigate();
  const [context, setContext] = useState<TrainContext | null>(null);
  const [pathResult, setPathResult] = useState<PathResult | null>(null);
  const [schedule, setSchedule] = useState<ScheduleResult | null>(null);
  const [loadingSchedule, setLoadingSchedule] = useState(false);

  useEffect(() => {
    if (trainId) schedulerApi.getTrainContext(trainId).then(setContext);
  }, [trainId]);

  const handleComputePath = async () => {
    if (trainId) {
      const res = await schedulerApi.computeAutoPath(trainId);
      setPathResult(res);
    }
  };

  const handleComputeSchedule = async () => {
    if (trainId) {
      setLoadingSchedule(true);
      const res = await schedulerApi.computeSchedule(trainId);
      setSchedule(res);
      setLoadingSchedule(false);
    }
  };

  if (!context) return <div className="p-8 text-slate-400">Loading...</div>;

  return (
      <div className="h-full bg-[#0b101b] text-white p-6 overflow-y-auto">
        {/* HEADER */}
        <div className="flex items-center gap-4 border-b border-white/10 pb-6 mb-6">
          <button onClick={() => navigate('/scheduler')}
                  className="p-2 hover:bg-white/10 rounded-full"><ArrowLeft size={20}/></button>
          <div>
            <h1 className="text-2xl font-bold">{context.code} <span
                className="text-sm font-normal text-slate-400">({context.status})</span></h1>
            <p className="text-slate-400 text-sm">{context.origin} → {context.destination}</p>
          </div>
        </div>

        <div className="grid grid-cols-12 gap-6">
          {/* PATH SECTION */}
          <div className="col-span-4 bg-slate-900/40 border border-white/10 rounded-xl p-5 h-fit">
            <h3 className="font-semibold mb-4 flex gap-2"><GitBranch size={16}
                                                                     className="text-blue-400"/> Path
              Definition</h3>
            <button onClick={handleComputePath}
                    className="w-full py-2 bg-blue-600 hover:bg-blue-500 rounded text-sm mb-4">Compute
              Auto Path
            </button>

            {pathResult && (
                <div className="space-y-2">
                  {pathResult.segments.map((seg, i) => (
                      <div key={i}
                           className="text-sm p-2 bg-white/5 rounded border border-white/5 flex justify-between">
                        <span>{seg.fromNode} → {seg.toNode}</span>
                        <span className="text-[10px] bg-white/10 px-1 rounded">{seg.lineType}</span>
                      </div>
                  ))}
                </div>
            )}
          </div>

          {/* SCHEDULE SECTION */}
          <div className="col-span-8 flex flex-col gap-4">
            <div
                className="flex justify-between items-center bg-slate-900/40 border border-white/10 p-4 rounded-xl">
              <h3 className="font-semibold">Schedule</h3>
              <div className="flex gap-2">
                <button onClick={handleComputeSchedule} disabled={!pathResult || loadingSchedule}
                        className="px-4 py-2 bg-slate-700 hover:bg-slate-600 rounded text-sm disabled:opacity-50 flex gap-2 items-center">
                  <Play size={14}/> {loadingSchedule ? 'Calculating...' : 'Compute'}
                </button>
                <button onClick={() => alert('Saved!')} disabled={!schedule}
                        className="px-4 py-2 bg-emerald-600 hover:bg-emerald-500 rounded text-sm disabled:opacity-50 flex gap-2 items-center">
                  <Save size={14}/> Commit
                </button>
              </div>
            </div>

            {schedule && (
                <div className="space-y-4 animate-in fade-in slide-in-from-bottom-2">
                  {/* Conflicts */}
                  {schedule.conflicts.length > 0 && (
                      <div className="bg-red-500/10 border border-red-500/20 rounded-xl p-4">
                        <h4 className="text-red-400 text-sm font-bold flex gap-2 items-center mb-2">
                          <AlertOctagon size={16}/> Conflicts Detected</h4>
                        {schedule.conflicts.map(c => (
                            <div key={c.id} className="text-sm text-red-200">Conflict
                              with {c.conflictingTrainCode} at {c.location} ({c.startTime})</div>
                        ))}
                      </div>
                  )}

                  {/* Table */}
                  <div
                      className="bg-slate-900/40 border border-white/10 rounded-xl overflow-hidden">
                    <table className="w-full text-sm text-left">
                      <thead className="bg-white/5 text-slate-400">
                      <tr>
                        <th className="p-3">Location</th>
                        <th className="p-3">Arr</th>
                        <th className="p-3">Dep</th>
                        <th className="p-3">Type</th>
                      </tr>
                      </thead>
                      <tbody className="divide-y divide-white/5 text-slate-300">
                      {schedule.passageTimes.map((pt, i) => (
                          <tr key={i}>
                            <td className="p-3">{pt.locationName}</td>
                            <td className="p-3 font-mono">{pt.arrivalTime}</td>
                            <td className="p-3 font-mono">{pt.departureTime}</td>
                            <td className="p-3"><span
                                className={`text-[10px] px-1 rounded ${pt.type === 'STOP' ? 'bg-yellow-500/20 text-yellow-400' : 'bg-slate-700'}`}>{pt.type}</span>
                            </td>
                          </tr>
                      ))}
                      </tbody>
                    </table>
                  </div>
                </div>
            )}
          </div>
        </div>
      </div>
  );
}
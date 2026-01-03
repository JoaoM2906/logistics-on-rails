import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { schedulerApi } from '../modules/scheduler/api'; // Import corrigido
import { PendingTrain } from '@/modules/scheduler/types';
import { ArrowRight, AlertTriangle } from 'lucide-react';

export default function SchedulerList() {
    const [trains, setTrains] = useState<PendingTrain[]>([]);
    const navigate = useNavigate();

    useEffect(() => {
        schedulerApi.getPendingTrains().then(setTrains);
    }, []);

    return (
        <div className="h-full w-full bg-[#0b101b] p-8 font-sans overflow-y-auto">
            <h1 className="text-2xl font-bold text-white mb-6">Train Dispatcher</h1>

            <div className="rounded-xl border border-white/10 bg-slate-900/40 backdrop-blur-md overflow-hidden">
                <table className="w-full text-left border-collapse">
                    <thead className="bg-white/5 text-xs uppercase text-slate-400">
                    <tr>
                        <th className="p-4">Code</th>
                        <th className="p-4">Route</th>
                        <th className="p-4">Status</th>
                        <th className="p-4">Action</th>
                    </tr>
                    </thead>
                    <tbody className="divide-y divide-white/5 text-slate-300">
                    {trains.map((t) => (
                        <tr key={t.id} className="hover:bg-white/5 cursor-pointer" onClick={() => navigate(`/scheduler/train/${t.id}`)}>
                            <td className="p-4 font-bold text-blue-400">{t.code}</td>
                            <td className="p-4">{t.origin} → {t.destination}</td>
                            <td className="p-4">
                  <span className={`px-2 py-1 rounded text-xs font-bold flex items-center gap-1 w-fit ${t.status === 'CONFLICT' ? 'bg-red-500/10 text-red-500' : 'bg-emerald-500/10 text-emerald-500'}`}>
                     {t.status === 'CONFLICT' && <AlertTriangle size={12}/>} {t.status}
                  </span>
                            </td>
                            <td className="p-4"><ArrowRight size={18} className="text-slate-500"/></td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>
        </div>
    );
}
import React from 'react';
import { Clock, AlertTriangle } from 'lucide-react';

export default function USLP10() {
    return (
        <div className="h-full w-full flex flex-col items-center justify-center bg-[#0b101b] text-slate-400">
            <div className="bg-slate-900/50 p-8 rounded-2xl border border-white/10 flex flex-col items-center shadow-2xl">
                <div className="w-16 h-16 bg-emerald-500/10 rounded-full flex items-center justify-center mb-4 border border-emerald-500/20">
                    <Clock size={32} className="text-emerald-400" />
                </div>
                <h2 className="text-2xl font-bold text-white mb-2">Traffic Scheduler (USLP10)</h2>
                <p className="text-sm max-w-md text-center mb-6">
                    This module handles train scheduling, physics-based speed calculations, and collision prevention for single-line tracks.
                </p>
                <span className="flex items-center gap-2 text-xs font-mono bg-white/5 px-3 py-1 rounded-full border border-white/5">
          <AlertTriangle size={12} className="text-yellow-400" /> UNDER CONSTRUCTION
        </span>
            </div>
        </div>
    );
}
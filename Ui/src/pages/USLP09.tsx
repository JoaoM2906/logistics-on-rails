import React from 'react';
import { TrainFront, Hammer } from 'lucide-react';

export default function USLP09() {
    return (
        <div className="h-full w-full flex flex-col items-center justify-center bg-[#0b101b] text-slate-400">
            <div className="bg-slate-900/50 p-8 rounded-2xl border border-white/10 flex flex-col items-center shadow-2xl">
                <div className="w-16 h-16 bg-blue-500/10 rounded-full flex items-center justify-center mb-4 border border-blue-500/20">
                    <TrainFront size={32} className="text-blue-400" />
                </div>
                <h2 className="text-2xl font-bold text-white mb-2">Train Assembler (USLP09)</h2>
                <p className="text-sm max-w-md text-center mb-6">
                    In this module, the Traffic Manager will assemble trains by selecting locomotives and wagons (rolling stock) for the defined routes.
                </p>
                <span className="flex items-center gap-2 text-xs font-mono bg-white/5 px-3 py-1 rounded-full border border-white/5">
          <Hammer size={12} className="text-yellow-400" /> UNDER CONSTRUCTION
        </span>
            </div>
        </div>
    );
}
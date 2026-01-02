import React from 'react';
import { ArrowUpRight, ArrowDownRight, Minus, Activity, Radio, Zap } from 'lucide-react';
import { AreaChart, Area, ResponsiveContainer } from 'recharts';
import { useDashboard } from '../modules/dashboard/useDashboard';
import { KpiData, StatusColor, TrendDirection } from '../modules/dashboard/data';
import { PortugalMap } from '@/components/ui/PortugalMap';

// --- VISUAL STYLES: FORCED VIBRANCY ---
const getColorStyles = (color: StatusColor) => {
  switch (color) {
    case 'emerald': return {
      // Bright Green for "Active"
      value: 'text-emerald-400 drop-shadow-[0_0_8px_rgba(52,211,153,0.5)]',
      title: 'text-emerald-300/80',
      border: 'border-emerald-500/30',
      bg: 'bg-emerald-500/10',
      badgeText: 'text-emerald-300',
      badgeBorder: 'border-emerald-500/30',
      icon: 'text-emerald-400'
    };
    case 'yellow': return {
      // Bright Yellow for "Load"
      value: 'text-yellow-400 drop-shadow-[0_0_8px_rgba(250,204,21,0.5)]',
      title: 'text-yellow-200/80',
      border: 'border-yellow-500/30',
      bg: 'bg-yellow-500/10',
      badgeText: 'text-yellow-300',
      badgeBorder: 'border-yellow-500/30',
      icon: 'text-yellow-400'
    };
    case 'red': return {
      // Neon Red for "Alerts"
      value: 'text-red-500 drop-shadow-[0_0_8px_rgba(239,68,68,0.6)]',
      title: 'text-red-300/80',
      border: 'border-red-500/30',
      bg: 'bg-red-500/10',
      badgeText: 'text-red-300',
      badgeBorder: 'border-red-500/30',
      icon: 'text-red-400'
    };
    default: return {
      // Electric Blue for "Orders"
      value: 'text-blue-400 drop-shadow-[0_0_8px_rgba(96,165,250,0.5)]',
      title: 'text-blue-300/80',
      border: 'border-blue-500/30',
      bg: 'bg-blue-500/10',
      badgeText: 'text-blue-300',
      badgeBorder: 'border-blue-500/30',
      icon: 'text-blue-400'
    };
  }
};

const TrendIcon = ({ direction }: { direction: TrendDirection }) => {
  if (direction === 'up') return <ArrowUpRight size={16} />;
  if (direction === 'down') return <ArrowDownRight size={16} />;
  return <Minus size={16} />;
};

// --- KPI CARD ---
const KpiCard = ({ data }: { data: KpiData }) => {
  const styles = getColorStyles(data.statusColor);

  return (
      <div className={`
      relative overflow-hidden rounded-xl p-5 h-full transition-all duration-300
      bg-slate-900/60 backdrop-blur-md border 
      ${styles.border} /* Colored Border */
      hover:shadow-2xl hover:scale-[1.02] hover:-translate-y-1
    `}>
        <div className="relative z-10 flex flex-col justify-between h-full min-h-[100px]">
          <div>
            {/* TITLE with slight tint */}
            <p className={`text-xs font-bold uppercase tracking-widest ${styles.title}`}>
              {data.title}
            </p>

            {/* BIG VALUE with Glow */}
            <h3 className={`mt-2 text-4xl font-extrabold tracking-tight ${styles.value}`}>
              {data.value}
            </h3>
          </div>

          {/* Trend Badge */}
          <div className="mt-4 flex items-center">
            <div className={`
            flex items-center gap-1.5 px-2.5 py-1 rounded text-[10px] font-bold uppercase tracking-wide 
            border ${styles.bg} ${styles.badgeBorder} ${styles.badgeText}
          `}>
              <span className={styles.icon}><TrendIcon direction={data.trendDirection} /></span>
              <span>{data.trendLabel}</span>
            </div>
          </div>
        </div>

        {/* Background Chart */}
        <div className="absolute bottom-0 left-0 right-0 h-24 opacity-30 pointer-events-none mix-blend-screen">
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart data={data.chartData}>
              <defs>
                <linearGradient id={`grad-${data.id}`} x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor="currentColor" stopOpacity={0.5} className={styles.value.split(' ')[0]} />
                  <stop offset="100%" stopColor="currentColor" stopOpacity={0} className={styles.value.split(' ')[0]} />
                </linearGradient>
              </defs>
              <Area
                  type="monotone"
                  dataKey="value"
                  stroke="currentColor"
                  strokeWidth={3}
                  fill={`url(#grad-${data.id})`}
                  className={styles.value.split(' ')[0]}
                  isAnimationActive={false}
              />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      </div>
  );
};

// --- MAIN DASHBOARD ---
export default function Dashboard() {
  const { data, isLoading } = useDashboard();

  if (isLoading || !data) {
    return (
        <div className="h-full flex items-center justify-center bg-[#0b101b] text-slate-500 font-mono text-sm">
          <Activity className="animate-spin mr-2 text-emerald-500" /> INITIALIZING SYSTEM...
        </div>
    );
  }

  return (
      <div
          className="h-full w-full overflow-y-auto bg-[#0b101b] p-6 font-sans relative"
          style={{ backgroundImage: 'radial-gradient(circle at 50% 0%, #1e293b 0%, #0b101b 60%)' }}
      >
        {/* HEADER */}
        <div className="relative z-10 mb-8 flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-white tracking-tight flex items-center gap-2">
              Operations Overview
            </h1>
            <p className="text-xs text-slate-400 mt-1 flex items-center gap-1.5 font-medium">
              <Radio size={12} className="text-emerald-500 animate-pulse" />
              LIVE DATA STREAM • SECURE CONNECTION
            </p>
          </div>

          <div className="flex items-center gap-2 px-3 py-1.5 rounded-full bg-emerald-500/10 border border-emerald-500/20 shadow-[0_0_15px_rgba(16,185,129,0.2)]">
          <span className="relative flex h-2 w-2">
            <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
            <span className="relative inline-flex rounded-full h-2 w-2 bg-emerald-500"></span>
          </span>
            <span className="text-[10px] font-bold text-emerald-400 tracking-wider">SYSTEM ONLINE</span>
          </div>
        </div>

        {/* 1. TOP ROW: KPI CARDS */}
        <div className="relative z-10 grid grid-cols-4 gap-6 mb-6">
          {data.kpis.map((kpi) => (
              <KpiCard key={kpi.id} data={kpi} />
          ))}
        </div>

        {/* 2. BOTTOM SECTION */}
        <div className="relative z-10 grid grid-cols-12 gap-6 h-[600px] mb-6">

          {/* MAP PANEL */}
          <div className="col-span-9 rounded-xl border border-white/10 bg-slate-900/40 backdrop-blur-md overflow-hidden flex flex-col relative shadow-2xl">
            <div className="z-20 flex justify-between items-center p-4 border-b border-white/5 bg-slate-900/50 backdrop-blur-sm">
              <h3 className="font-semibold text-white flex items-center gap-2 text-sm">
                <Zap size={14} className="text-yellow-400 fill-yellow-400" /> Network Map (Portugal)
              </h3>
            </div>
            <div className="flex-1 bg-[#0b101b]/50 relative w-full overflow-hidden">
              <PortugalMap />
            </div>
          </div>

          {/* LIVE FEED PANEL */}
          <div className="col-span-3 rounded-xl border border-white/10 bg-slate-900/40 backdrop-blur-md overflow-hidden flex flex-col h-full shadow-2xl">

            {/* Header with BRIGHTER Live Indicator */}
            <div className="p-4 border-b border-white/5 flex items-center justify-between bg-slate-900/50 backdrop-blur-sm">
              <h3 className="font-semibold text-white text-sm">Live Feed</h3>
              <div className="flex items-center gap-1.5 px-2 py-0.5 rounded bg-red-500/10 border border-red-500/30 shadow-[0_0_10px_rgba(239,68,68,0.3)]">
                <div className="w-1.5 h-1.5 rounded-full bg-red-500 animate-pulse shadow-[0_0_5px_#ef4444]" />
                <span className="text-[9px] font-bold text-red-500 tracking-widest">LIVE</span>
              </div>
            </div>

            <div className="flex-1 overflow-y-auto p-4 space-y-6 scrollbar-none">
              {data.activityLog.map((log, i) => (
                  <div key={log.id} className="relative pl-6 group">
                    {i !== data.activityLog.length - 1 && (
                        <div className="absolute left-[5px] top-2 bottom-[-24px] w-[1px] bg-slate-800 group-hover:bg-slate-700 transition-colors"></div>
                    )}

                    {/* Dot Color Matching Status */}
                    <div className={`
                  absolute left-0 top-1.5 w-2.5 h-2.5 rounded-full border-2 border-[#0b101b] transition-all duration-300 group-hover:scale-125
                  ${log.statusColor === 'emerald' ? 'bg-emerald-400 shadow-[0_0_8px_#34d399]' : 'bg-blue-400 shadow-[0_0_8px_#60a5fa]'}
                `}></div>

                    <p className="text-xs font-medium text-slate-300 leading-relaxed group-hover:text-white transition-colors">
                      {log.message}
                    </p>
                    <span className="text-[10px] text-slate-500 font-mono mt-1 block opacity-60">
                  {log.timestamp}
                </span>
                  </div>
              ))}
            </div>
          </div>

        </div>
      </div>
  );
}
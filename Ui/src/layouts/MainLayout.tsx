import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { LayoutDashboard, Map, TrainFront, Clock, LogOut } from 'lucide-react';

export default function MainLayout({ children }: { children: React.ReactNode }) {
    const location = useLocation();

    // Adaptei os caminhos para baterem certo com os teus ficheiros
    const menuItems = [
        { path: '/', icon: <LayoutDashboard size={20} />, label: 'Dashboard' },
        { path: '/uslp08', icon: <Map size={20} />, label: 'Route Planner (US08)' },
        { path: '/uslp09', icon: <TrainFront size={20} />, label: 'Train Assembler (US09)' },
        { path: '/uslp10', icon: <Clock size={20} />, label: 'Traffic Control (US10)' },
    ];

    return (
        <div className="flex h-screen w-full bg-[#0b101b] bg-grid-pattern overflow-hidden text-slate-200 font-sans">

            {/* SIDEBAR */}
            <aside className="w-64 flex-none bg-slate-900/80 backdrop-blur-md border-r border-white/10 flex flex-col z-50">
                {/* Logo Area */}
                <div className="p-6 border-b border-white/10 flex items-center gap-3">
                    <div className="w-8 h-8 bg-emerald-500 rounded flex items-center justify-center shadow-[0_0_15px_rgba(16,185,129,0.4)]">
                        <span className="font-bold text-slate-900 text-lg">R</span>
                    </div>
                    <span className="font-bold text-white tracking-wider">RAILWAY.OS</span>
                </div>

                {/* Navigation */}
                <nav className="flex-1 p-4 space-y-2">
                    {menuItems.map((item) => {
                        const isActive = location.pathname === item.path;
                        return (
                            <Link
                                key={item.path}
                                to={item.path}
                                className={`flex items-center gap-3 px-4 py-3 rounded-lg transition-all duration-200 ${
                                    isActive
                                        ? 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 shadow-[0_0_10px_rgba(16,185,129,0.1)]'
                                        : 'hover:bg-white/5 hover:text-white'
                                }`}
                            >
                                {item.icon}
                                <span className="text-sm font-medium">{item.label}</span>
                            </Link>
                        );
                    })}
                </nav>

                {/* User Footer */}
                <div className="p-4 border-t border-white/10">
                    <button className="flex items-center gap-3 w-full px-4 py-2 hover:bg-red-500/10 hover:text-red-400 rounded-lg transition-colors text-slate-400">
                        <LogOut size={18} />
                        <span className="text-sm">Logout</span>
                    </button>
                </div>
            </aside>

            {/* MAIN CONTENT AREA */}
            <main className="flex-1 relative overflow-hidden">
                {children}
            </main>
        </div>
    );
}
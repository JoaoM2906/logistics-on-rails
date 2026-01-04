import { Outlet, Link, useLocation } from "react-router-dom";
import { LayoutDashboard, Map, TrainFront, ArrowRightLeft, Settings } from "lucide-react";

export default function AppShell() {
  const location = useLocation();

  const getLinkClass = (path: string) => {
    // treat subpaths as active too (e.g., /uslp09/details)
    const isActive = location.pathname === path || location.pathname.startsWith(path + '/') || location.pathname === path + '/';
    // IMPROVED STYLING:
    return `flex items-center gap-3 px-3 py-2 rounded-md transition-all duration-200 text-sm font-medium ${
        isActive
            ? "bg-primary/20 text-white shadow-[0_0_15px_rgba(124,58,237,0.3)] border border-primary/20"
            : "text-slate-400 hover:bg-white/5 hover:text-white"
    }`;
  };

  return (
      <div className="flex h-screen w-full bg-background overflow-hidden font-sans">

        {/* SIDEBAR */}
        <aside className="w-64 border-r border-border bg-[#0b101b] flex flex-col shadow-xl z-50">
          <div className="p-6 h-16 flex items-center border-b border-white/5">
            <h1 className="font-bold text-lg tracking-tight text-white flex items-center gap-2">
              <div className="p-1.5 bg-primary rounded-md">
                <TrainFront size={16} className="text-white" />
              </div>
              RailOps
            </h1>
          </div>

          <nav className="flex-1 px-4 space-y-2 mt-6">
            <p className="text-[10px] font-bold text-slate-500 px-2 mb-3 uppercase tracking-widest">
              Main Module
            </p>
            <Link to="/" className={getLinkClass("/")}>
              <LayoutDashboard size={18} />
              Dashboard
            </Link>

            <p className="text-[10px] font-bold text-slate-500 px-2 mb-3 mt-6 uppercase tracking-widest">
              Logistics (USLP)
            </p>
            <Link to="/uslp08" className={getLinkClass("/uslp08")}>
              <Map size={18} />
              Route Planning
            </Link>
            <Link to="/uslp09" className={getLinkClass("/uslp09")}>
              <TrainFront size={18} />
              Assembly
            </Link>
            <Link to="/uslp10" className={getLinkClass("/uslp10")}>
              <ArrowRightLeft size={18} />
              Dispatch
            </Link>
          </nav>

          <div className="p-4 border-t border-white/5 bg-black/20">
            <button className="flex items-center gap-3 px-3 py-2 w-full text-sm font-medium text-slate-400 hover:text-white transition-colors">
              <Settings size={18} />
              System Settings
            </button>
          </div>
        </aside>

        {/* MAIN CONTENT */}
        <main className="flex-1 flex flex-col h-full overflow-hidden relative bg-background w-full">
          {/* Added w-full just to be safe */}
          <Outlet />
        </main>
      </div>
  );
}
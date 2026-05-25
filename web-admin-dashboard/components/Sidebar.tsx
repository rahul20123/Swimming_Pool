import React, { useState } from 'react';
import { 
  Waves, 
  LayoutDashboard, 
  CalendarCheck, 
  Droplet, 
  Users, 
  UserSquare, 
  Layers, 
  Menu, 
  X,
  Sparkles
} from 'lucide-react';

interface SidebarProps {
  activeTab: string;
  setActiveTab: (tab: string) => void;
  currentUser: { name: string; email: string; role: string };
}

export default function Sidebar({ activeTab, setActiveTab, currentUser }: SidebarProps) {
  const [isOpen, setIsOpen] = useState(false);

  const menuItems = [
    { id: 'analytics', label: 'Overview & Stats', icon: LayoutDashboard },
    { id: 'bookings', label: 'Booking Desk', icon: CalendarCheck },
    { id: 'pools', label: 'Pool Management', icon: Droplet },
    { id: 'users', label: 'Member Database', icon: Users },
  ];

  const getRoleBadgeColor = (role: string) => {
    switch(role.toLowerCase()) {
      case 'owner': return 'bg-rose-500/20 text-rose-300 border-rose-500/30';
      case 'admin': return 'bg-teal-500/20 text-teal-300 border-teal-500/30';
      case 'manager': return 'bg-amber-500/20 text-amber-300 border-amber-500/30';
      default: return 'bg-slate-500/20 text-slate-300 border-slate-500/30';
    }
  };

  return (
    <>
      {/* Mobile Header / Burger Toggle Bar */}
      <div className="lg:hidden flex items-center justify-between px-6 py-4 bg-ocean-950/80 backdrop-blur-md border-b border-white/5 sticky top-0 z-50">
        <div className="flex items-center gap-2">
          <div className="p-2 bg-teal-500/10 rounded-xl border border-teal-400/20 text-teal-400">
            <Waves className="w-6 h-6 animate-pulse" />
          </div>
          <div>
            <h1 className="font-bold text-sm tracking-wider text-white uppercase">BAU Pool Admin</h1>
            <span className="text-[10px] text-teal-400 font-mono">Web Live Workspace</span>
          </div>
        </div>
        <button 
          onClick={() => setIsOpen(!isOpen)}
          className="p-2 bg-ocean-850 rounded-xl border border-white/10 text-slate-300 hover:text-white"
        >
          {isOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
        </button>
      </div>

      {/* Sidebar Overlay for Mobile backdrop */}
      {isOpen && (
        <div 
          onClick={() => setIsOpen(false)}
          className="fixed inset-0 bg-black/60 backdrop-blur-sm z-45 lg:hidden"
        />
      )}

      {/* Main Sidebar Panel */}
      <aside className={`
        fixed inset-y-0 left-0 z-50 lg:sticky lg:top-0 w-[280px] h-screen glass-panel flex flex-col justify-between 
        transition-all duration-300 ease-out border-r border-white/5 shadow-2xl lg:shadow-none
        translate-x-0 ${isOpen ? 'translate-x-[0px]' : '-translate-x-[280px] lg:translate-x-0'}
      `}>
        {/* Brand Header */}
        <div>
          <div className="p-6 border-b border-white/5 flex items-center gap-3">
            <div className="p-2.5 bg-gradient-to-tr from-teal-500/20 to-blue-500/20 rounded-xl border border-teal-400/30 text-teal-400 glow-teal">
              <Waves className="w-7 h-7" />
            </div>
            <div>
              <div className="flex items-center gap-1">
                <h1 className="font-extrabold text-base tracking-wide text-white uppercase header-font">BAU SWIMMING</h1>
                <Sparkles className="w-3.5 h-3.5 text-teal-400 animate-bounce" />
              </div>
              <p className="text-[11px] text-teal-400/80 font-mono uppercase tracking-widest leading-none mt-1">
                Admin Control Room
              </p>
            </div>
          </div>

          {/* Navigation Links */}
          <nav className="p-4 space-y-1.5 mt-4">
            {menuItems.map((item) => {
              const Icon = item.icon;
              const isActive = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  onClick={() => {
                    setActiveTab(item.id);
                    setIsOpen(false);
                  }}
                  className={`
                    w-full flex items-center gap-3.5 px-4.5 py-3 rounded-xl font-medium text-sm transition-all duration-200
                    ${isActive 
                      ? 'bg-gradient-to-r from-teal-500/15 to-transparent text-white border-l-4 border-teal-400 pl-3.5 glow-teal' 
                      : 'text-slate-400 hover:text-white hover:bg-white/5 pl-4.5'
                    }
                  `}
                >
                  <Icon className={`w-5 h-5 transition-transform duration-300 ${isActive ? 'scale-110 text-teal-400' : 'text-slate-400'}`} />
                  {item.label}
                </button>
              );
            })}
          </nav>
        </div>

        {/* User Status Block */}
        <div className="p-4 border-t border-white/5 bg-ocean-950/40">
          <div className="p-3.5 bg-ocean-850/60 rounded-xl border border-white/5 flex items-start gap-3">
            <div className="w-10 h-10 rounded-lg bg-teal-500/10 flex items-center justify-center text-teal-400 font-bold border border-teal-500/20 shadow-inner">
              {currentUser.name.charAt(0)}
            </div>
            <div className="overflow-hidden flex-1">
              <div className="flex items-center justify-between gap-1">
                <p className="text-xs font-semibold text-slate-200 truncate">{currentUser.name}</p>
                <span className={`text-[9px] px-1.5 py-0.5 rounded font-mono uppercase border font-bold ${getRoleBadgeColor(currentUser.role)}`}>
                  {currentUser.role}
                </span>
              </div>
              <p className="text-[10px] text-slate-400 truncate mt-0.5 font-mono">{currentUser.email}</p>
              <div className="flex items-center gap-1.5 mt-2">
                <span className="w-1.5 h-1.5 rounded-full bg-teal-400 animate-ping" />
                <span className="text-[10px] text-teal-400/90 font-mono tracking-wider uppercase font-semibold">Active Session</span>
              </div>
            </div>
          </div>
        </div>
      </aside>
    </>
  );
}

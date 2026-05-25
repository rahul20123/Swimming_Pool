'use client';

import React, { useState } from 'react';
import { 
  Bell, 
  Menu, 
  Waves, 
  Sparkles, 
  Volume2,
  Trash2,
  X,
  Clock
} from 'lucide-react';
import Sidebar from '@/components/Sidebar';
import AnalyticsTab from '@/components/AnalyticsTab';
import BookingsTab from '@/components/BookingsTab';
import PoolsTab from '@/components/PoolsTab';
import UsersTab from '@/components/UsersTab';
import { 
  initialPools, 
  initialBookings, 
  initialProfiles, 
  initialNotifications,
  Pool,
  Booking,
  UserProfile,
  NotificationLog 
} from '@/components/mockData';

export default function AdminPage() {
  const [activeTab, setActiveTab] = useState('analytics');
  
  // High-fidelity synchronized central states
  const [pools, setPools] = useState<Pool[]>(initialPools);
  const [bookings, setBookings] = useState<Booking[]>(initialBookings);
  const [users, setUsers] = useState<UserProfile[]>(initialProfiles);
  const [notifications, setNotifications] = useState<NotificationLog[]>(initialNotifications);
  
  const [showNotifications, setShowNotifications] = useState(false);

  // Hardcoded active admin operator profile context matching standard schemas
  const currentOperator = {
    name: "Rahul Raj",
    email: "rahulraj.kumar65@gmail.com",
    role: "owner"
  };

  const unreadCount = notifications.filter(n => !n.isRead).length;

  const markAllNotificationsRead = () => {
    setNotifications(prev => prev.map(n => ({ ...n, isRead: true })));
  };

  const clearNotification = (id: number) => {
    setNotifications(prev => prev.filter(n => n.id !== id));
  };

  // Helper title strings for dashboard tabs
  const getTabTitle = () => {
    switch (activeTab) {
      case 'analytics': return 'Web Analytics Engine';
      case 'bookings': return 'Real-time Booking Desk';
      case 'pools': return 'Operational Pool Setup';
      case 'users': return 'Security & Member Roster';
      default: return 'Admin Console';
    }
  };

  return (
    <div className="flex min-h-screen bg-ocean-950/95 overflow-hidden font-sans">
      {/* Visual background atmospheric lights */}
      <div className="absolute top-0 left-1/4 w-96 h-96 rounded-full bg-teal-500/5 blur-[120px] pointer-events-none" />
      <div className="absolute bottom-10 right-1/4 w-96 h-96 rounded-full bg-blue-500/5 blur-[120px] pointer-events-none" />

      {/* Responsive Left Navigation App Sidebar */}
      <Sidebar 
        activeTab={activeTab} 
        setActiveTab={setActiveTab} 
        currentUser={currentOperator} 
      />

      {/* Right Core Content Frame */}
      <div className="flex-1 flex flex-col min-w-0 max-h-screen overflow-y-auto">
        {/* Global Toolbar Header */}
        <header className="px-6 py-4 border-b border-white/5 bg-ocean-900/40 backdrop-blur-md flex items-center justify-between sticky top-0 z-40">
          <div className="flex items-center gap-2">
            <span className="hidden lg:inline-flex items-center gap-1 text-xs text-teal-400 font-mono font-bold tracking-wider uppercase bg-teal-500/10 px-2.5 py-1 rounded-lg border border-teal-500/10">
              {getTabTitle()}
            </span>
          </div>

          {/* Quick Toolbar Widgets */}
          <div className="flex items-center gap-4">
            {/* Real-time Notification dropdown handler */}
            <div className="relative">
              <button 
                onClick={() => setShowNotifications(!showNotifications)}
                className="p-2.5 bg-ocean-850 hover:bg-ocean-800 border border-white/5 rounded-xl text-slate-300 hover:text-white transition relative"
              >
                <Bell className="w-5 h-5" />
                {unreadCount > 0 && (
                  <span className="absolute top-1.5 right-1.5 w-4 h-4 bg-teal-400 hover:bg-teal-300 text-slate-950 font-bold text-[9px] flex items-center justify-center rounded-full border border-ocean-950 font-mono animate-pulse">
                    {unreadCount}
                  </span>
                )}
              </button>

              {/* Notification drop menu drawer */}
              {showNotifications && (
                <div className="absolute right-0 mt-3.5 w-80 glass-panel border border-teal-500/20 rounded-2xl shadow-2xl overflow-hidden z-50 animate-fade-in text-xs">
                  <div className="p-4 border-b border-white/5 bg-ocean-950/60 flex items-center justify-between">
                    <span className="font-bold text-slate-200">Alert Center Logs</span>
                    {unreadCount > 0 && (
                      <button 
                        onClick={markAllNotificationsRead}
                        className="text-[10px] text-teal-400 font-medium hover:underline"
                      >
                        Mark read
                      </button>
                    )}
                  </div>

                  <div className="max-h-64 overflow-y-auto divide-y divide-white/5">
                    {notifications.length === 0 ? (
                      <p className="p-6 text-center text-slate-500">No active system status logs reported.</p>
                    ) : (
                      notifications.map((notif) => (
                        <div 
                          key={notif.id} 
                          className={`p-3.5 transition hover:bg-white/5 flex items-start gap-3 relative group ${!notif.isRead ? 'bg-teal-500/5' : ''}`}
                        >
                          <div className="flex-1 space-y-1">
                            <h4 className="font-semibold text-slate-200 text-[11px] leading-tight flex items-center gap-1">
                              {!notif.isRead && <span className="w-1.5 h-1.5 rounded-full bg-teal-400 inline-block" />}
                              {notif.title}
                            </h4>
                            <p className="text-[10px] text-slate-400 leading-normal">{notif.message}</p>
                            <span className="text-[9px] text-slate-500 font-mono block pt-1 flex items-center gap-1">
                              <Clock className="w-2.5 h-2.5" /> Just now
                            </span>
                          </div>
                          <button 
                            onClick={() => clearNotification(notif.id)}
                            className="text-slate-500 hover:text-rose-400 opacity-0 group-hover:opacity-100 transition absolute right-2.5 top-2.5"
                          >
                            <X className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      ))
                    )}
                  </div>
                </div>
              )}
            </div>

            {/* Admin status chip */}
            <div className="items-center gap-2.5 hidden sm:flex">
              <div className="text-right">
                <span className="text-xs font-semibold text-slate-200 block leading-tight">{currentOperator.name}</span>
                <span className="text-[9px] font-mono tracking-widest uppercase font-bold text-teal-400">{currentOperator.role}</span>
              </div>
              <div className="w-9 h-9 rounded-xl bg-teal-500/10 border border-teal-500/20 flex items-center justify-center font-bold text-teal-400">
                {currentOperator.name.charAt(0)}
              </div>
            </div>
          </div>
        </header>

        {/* Core Screen Frame Grid */}
        <main className="flex-grow p-6 md:p-8 max-w-[1500px] mx-auto w-full">
          {activeTab === 'analytics' && (
            <AnalyticsTab 
              pools={pools} 
              bookings={bookings} 
              users={users} 
            />
          )}

          {activeTab === 'bookings' && (
            <BookingsTab 
              bookings={bookings} 
              setBookings={setBookings} 
              users={users} 
              setUsers={setUsers}
              notifications={notifications}
              setNotifications={setNotifications} 
            />
          )}

          {activeTab === 'pools' && (
            <PoolsTab 
              pools={pools} 
              setPools={setPools} 
            />
          )}

          {activeTab === 'users' && (
            <UsersTab 
              users={users} 
              setUsers={setUsers} 
              notifications={notifications}
              setNotifications={setNotifications} 
            />
          )}
        </main>
      </div>
    </div>
  );
}

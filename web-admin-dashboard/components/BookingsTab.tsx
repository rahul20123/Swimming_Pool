import React, { useState } from 'react';
import { 
  Search, 
  CheckCircle, 
  XCircle, 
  RefreshCw, 
  Phone, 
  Mail, 
  Clock, 
  Calendar,
  Users,
  Eye,
  Info
} from 'lucide-react';
import { Booking, UserProfile, NotificationLog } from './mockData';

interface BookingsTabProps {
  bookings: Booking[];
  setBookings: React.Dispatch<React.SetStateAction<Booking[]>>;
  users: UserProfile[];
  setUsers: React.Dispatch<React.SetStateAction<UserProfile[]>>;
  notifications: NotificationLog[];
  setNotifications: React.Dispatch<React.SetStateAction<NotificationLog[]>>;
}

export default function BookingsTab({ 
  bookings, 
  setBookings, 
  users, 
  setUsers,
  notifications,
  setNotifications
}: BookingsTabProps) {
  const [search, setSearch] = useState('');
  const [filterStatus, setFilterStatus] = useState<'All' | 'Confirmed' | 'Completed' | 'Cancelled'>('All');
  const [selectedBooking, setSelectedBooking] = useState<Booking | null>(null);

  // Filter Bookings Based on Search & Filter state
  const filteredBookings = bookings.filter((b) => {
    const matchesSearch = 
      b.userName.toLowerCase().includes(search.toLowerCase()) || 
      b.userEmail.toLowerCase().includes(search.toLowerCase()) || 
      b.poolName.toLowerCase().includes(search.toLowerCase()) ||
      b.userPhone.includes(search);
    const matchesFilter = filterStatus === 'All' || b.status === filterStatus;
    return matchesSearch && matchesFilter;
  });

  // Action: Approve Guest Entry (Mark "Completed")
  const handleApproveEntry = (id: number) => {
    setBookings(prev => prev.map(booking => {
      if (booking.id === id) {
        // Log Notification
        const newLog: NotificationLog = {
          id: notifications.length + 1,
          title: "QR Entry Approved ✅",
          message: `Supervisor marked standard entry for booking #${booking.id} (${booking.userName}) at ${booking.poolName}.`,
          timestamp: Date.now(),
          isRead: false
        };
        setNotifications([newLog, ...notifications]);
        return { ...booking, status: 'Completed' };
      }
      return booking;
    }));
    // If selected panel sits open, refresh details
    if (selectedBooking && selectedBooking.id === id) {
      setSelectedBooking(prev => prev ? { ...prev, status: 'Completed' } : null);
    }
  };

  // Action: Process Refund & Cancel booking
  const handleTriggerRefund = (id: number) => {
    let bookingToRefund: Booking | null = null;
    
    setBookings(prev => prev.map(booking => {
      if (booking.id === id && booking.status !== 'Cancelled') {
        bookingToRefund = booking;
        return { ...booking, status: 'Cancelled', paymentStatus: 'Refunded' };
      }
      return booking;
    }));

    if (bookingToRefund) {
      const b = bookingToRefund as Booking;
      // Refund wallet balance if user email matches an active profile
      setUsers(prev => prev.map(profile => {
        if (profile.email === b.userEmail) {
          return { ...profile, walletBalance: profile.walletBalance + b.totalPrice };
        }
        return profile;
      }));

      // Log notification log
      const newLog: NotificationLog = {
        id: notifications.length + 1,
        title: `Refund Dispatched: ₹${b.totalPrice}`,
        message: `Wallet balance successfully refunded back to ${b.userName} (${b.userEmail}) for scheduling cancellation.`,
        timestamp: Date.now(),
        isRead: false
      };
      setNotifications([newLog, ...notifications]);

      if (selectedBooking && selectedBooking.id === id) {
        setSelectedBooking(prev => prev ? { ...prev, status: 'Cancelled', paymentStatus: 'Refunded' } : null);
      }
    }
  };

  const getStatusBadge = (status: Booking['status']) => {
    switch (status) {
      case 'Confirmed': return 'bg-teal-500/10 text-teal-300 border-teal-500/20';
      case 'Completed': return 'bg-emerald-500/10 text-emerald-300 border-emerald-500/20';
      case 'Cancelled': return 'bg-rose-500/10 text-rose-300 border-rose-500/20';
      default: return 'bg-slate-500/15 text-slate-300 border-slate-500/20';
    }
  };

  const getPaymentStatusBadge = (status: Booking['paymentStatus']) => {
    switch (status) {
      case 'Paid': return 'bg-teal-400/25 text-teal-100 uppercase text-[9px] border border-teal-400/30';
      case 'Pending': return 'bg-amber-400/20 text-amber-200 uppercase text-[9px] border border-amber-400/30';
      case 'Refunded': return 'bg-purple-500/20 text-purple-200 uppercase text-[9px] border border-purple-500/30';
    }
  };

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
        <div>
          <h2 className="text-xl md:text-2xl font-bold text-white header-font">Booking Desk & Entries</h2>
          <p className="text-xs text-slate-400 mt-1">Review active water slot schedules, check in swimmers, or dispatch instant refunds.</p>
        </div>
      </div>

      {/* Roster Controls Panel */}
      <div className="flex flex-col md:flex-row gap-4 items-stretch md:items-center justify-between">
        {/* Search controls */}
        <div className="relative flex-1 max-w-md">
          <Search className="absolute left-3.5 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
          <input
            type="text"
            placeholder="Search by name, email, pool, or phone..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full bg-ocean-850 border border-white/5 rounded-xl pl-10 pr-4 py-2.5 text-xs text-white focus:outline-none focus:border-teal-400 focus:ring-1 focus:ring-teal-400 transition"
          />
        </div>

        {/* View Segment Switchers */}
        <div className="flex gap-1.5 bg-slate-950/40 border border-white/5 p-1 rounded-xl scroll-x-auto">
          {(['All', 'Confirmed', 'Completed', 'Cancelled'] as const).map((status) => (
            <button
              key={status}
              onClick={() => setFilterStatus(status)}
              className={`
                px-3.5 py-1.5 rounded-lg text-xs font-medium transition
                ${filterStatus === status 
                  ? 'bg-teal-500/15 text-teal-300 font-semibold shadow-inner border border-teal-500/10' 
                  : 'text-slate-400 hover:text-white'
                }
              `}
            >
              {status}
            </button>
          ))}
        </div>
      </div>

      {/* Main Grid: Data table list and reactive side drawer */}
      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6 items-start">
        {/* Bookings Table List */}
        <div className="xl:col-span-2 glass-panel rounded-2xl overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full border-collapse text-left text-xs">
              <thead>
                <tr className="border-b border-white/5 text-slate-400 uppercase tracking-widest text-[9px] font-mono bg-ocean-950/40">
                  <th className="py-3 px-4">Booking ID</th>
                  <th className="py-3 px-4">User Details</th>
                  <th className="py-3 px-4">Schedule Location</th>
                  <th className="py-3 px-4">Group Status</th>
                  <th className="py-3 px-4">Pricing</th>
                  <th className="py-3 px-4">Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredBookings.length === 0 ? (
                  <tr>
                    <td colSpan={6} className="py-12 px-4 text-center">
                      <div className="flex flex-col items-center justify-center space-y-2">
                        <Info className="w-8 h-8 text-slate-500" />
                        <p className="text-slate-400 text-sm">No booked schedules found matching search query.</p>
                        <button 
                          onClick={() => { setSearch(''); setFilterStatus('All'); }}
                          className="text-xs text-teal-400 hover:underline font-medium"
                        >
                          Clear all filters
                        </button>
                      </div>
                    </td>
                  </tr>
                ) : (
                  filteredBookings.map((b) => (
                    <tr 
                      key={b.id} 
                      className={`
                        border-b border-white/5 transition hover:bg-white/5 cursor-pointer
                        ${selectedBooking?.id === b.id ? 'bg-teal-500/5' : ''}
                      `}
                      onClick={() => setSelectedBooking(b)}
                    >
                      {/* Booking ID */}
                      <td className="py-4 px-4 font-mono">
                        <span className="text-slate-400 font-bold block mb-1">#{b.id}</span>
                        <span className={`text-[10px] px-2 py-0.5 rounded-full border ${getStatusBadge(b.status)}`}>
                          {b.status}
                        </span>
                      </td>

                      {/* User Details */}
                      <td className="py-4 px-4">
                        <div className="font-semibold text-slate-200">{b.userName}</div>
                        <div className="text-[10px] text-slate-400 mt-0.5 font-mono">{b.userEmail}</div>
                      </td>

                      {/* Schedule details */}
                      <td className="py-4 px-4 space-y-1">
                        <div className="font-medium text-slate-300 text-xs truncate max-w-[150px]">{b.poolName}</div>
                        <div className="text-[10px] text-slate-400 flex items-center gap-1 font-mono">
                          <Calendar className="w-3.5 h-3.5 text-teal-400" /> {b.bookingDate}
                        </div>
                        <div className="text-[10px] text-teal-400 flex items-center gap-1 font-semi font-mono">
                          <Clock className="w-3.5 h-3.5" /> {b.timeSlot}
                        </div>
                      </td>

                      {/* Group and Type */}
                      <td className="py-4 px-4">
                        <span className="text-slate-300 flex items-center gap-1 font-medium">
                          <Users className="w-3.5 h-3.5 text-slate-400" /> 
                          {b.isGroupBooking ? `Group of ${b.groupSize}` : 'Solo Swimmer'}
                        </span>
                        <span className="text-[10px] text-slate-500 block mt-1">
                          {b.bookingType}
                        </span>
                      </td>

                      {/* Price & Payments */}
                      <td className="py-4 px-4 font-mono">
                        <div className="font-bold text-slate-200 mb-1">₹{b.totalPrice}</div>
                        <span className={`px-1 rounded ${getPaymentStatusBadge(b.paymentStatus)}`}>
                          {b.paymentStatus}
                        </span>
                      </td>

                      {/* Action buttons */}
                      <td className="py-4 px-4" onClick={(e) => e.stopPropagation()}>
                        <button
                          onClick={() => setSelectedBooking(b)}
                          className="p-1 px-2.5 bg-ocean-850 hover:bg-ocean-800 border border-white/5 rounded-lg text-slate-300 hover:text-white flex items-center gap-1 transition-all"
                        >
                          <Eye className="w-3.5 h-3.5" /> Details
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* Dynamic Detail Side Panel Drawer */}
        <div className="glass-panel p-6 rounded-2xl space-y-5 sticky top-24 border border-teal-500/10 shadow-lg relative overflow-hidden">
          {/* Wave visual background decoration */}
          <div className="pointer-events-none absolute bottom-0 right-0 left-0 h-10 opacity-[0.03] bg-[radial-gradient(ellipse_at_bottom,rgba(45,212,191,0.5),transparent_70%)]" />

          {selectedBooking ? (
            <div className="space-y-5 animate-fade-in">
              <div className="flex items-center justify-between border-b border-white/5 pb-3">
                <div>
                  <h3 className="text-sm font-bold text-slate-100 uppercase tracking-wider font-mono">Slot Voucher #{selectedBooking.id}</h3>
                  <p className="text-[10px] text-slate-400 font-mono mt-0.5">Created at dynamic UNIX stamp</p>
                </div>
                <span className={`text-[10px] px-2.5 py-1 rounded-full border ${getStatusBadge(selectedBooking.status)}`}>
                  {selectedBooking.status}
                </span>
              </div>

              {/* Swimmer contact metrics */}
              <div className="space-y-2.5">
                <span className="text-[10px] uppercase font-bold text-teal-400 tracking-wider font-mono">Member Details</span>
                <div className="bg-slate-950/40 p-3 rounded-xl border border-white/5 space-y-1.5">
                  <p className="text-xs font-bold text-slate-200">{selectedBooking.userName}</p>
                  <p className="text-[11px] text-slate-400 flex items-center gap-1.5 font-mono">
                    <Mail className="w-3.5 h-3.5 text-slate-400" /> {selectedBooking.userEmail}
                  </p>
                  <p className="text-[11px] text-slate-400 flex items-center gap-1.5 font-mono">
                    <Phone className="w-3.5 h-3.5 text-slate-400" /> {selectedBooking.userPhone}
                  </p>
                </div>
              </div>

              {/* Booking metrics layout */}
              <div className="grid grid-cols-2 gap-2.5">
                <div className="bg-slate-950/40 p-3 rounded-xl border border-white/5">
                  <span className="text-[10px] text-slate-400 font-mono block mb-1">Activity Pool</span>
                  <p className="text-xs font-bold text-slate-200 truncate">{selectedBooking.poolName}</p>
                </div>
                <div className="bg-slate-950/40 p-3 rounded-xl border border-white/5">
                  <span className="text-[10px] text-slate-400 font-mono block mb-1">Time Slot</span>
                  <p className="text-xs font-bold text-teal-300 font-mono">{selectedBooking.timeSlot}</p>
                </div>
                <div className="bg-slate-950/40 p-3 rounded-xl border border-white/5">
                  <span className="text-[10px] text-slate-400 font-mono block mb-1">Scheduled Date</span>
                  <p className="text-xs font-bold text-slate-200 font-mono">{selectedBooking.bookingDate}</p>
                </div>
                <div className="bg-slate-950/40 p-3 rounded-xl border border-white/5">
                  <span className="text-[10px] text-slate-400 font-mono block mb-1">Fee Structure</span>
                  <p className="text-xs font-bold text-white font-mono">₹{selectedBooking.totalPrice}</p>
                </div>
              </div>

              <div className="bg-slate-950/40 p-3 rounded-xl border border-white/5 flex justify-between items-center text-xs">
                <div>
                  <span className="text-[10px] text-slate-400 block font-mono">Billing Method</span>
                  <span className="font-semibold text-slate-200">{selectedBooking.paymentMethod}</span>
                </div>
                <span className={`px-2 py-0.5 rounded font-mono ${getPaymentStatusBadge(selectedBooking.paymentStatus)}`}>
                  {selectedBooking.paymentStatus}
                </span>
              </div>

              {/* Reactive actionable buttons mapping real scenarios */}
              <div className="space-y-2 pt-2">
                {selectedBooking.status === 'Confirmed' && (
                  <>
                    <button
                      onClick={() => handleApproveEntry(selectedBooking.id)}
                      className="w-full bg-gradient-to-r from-teal-500 to-cyan-400 text-slate-950 font-bold py-2.5 rounded-xl text-xs hover:opacity-95 transition flex items-center justify-center gap-1.5 glow-teal shadow-lg"
                    >
                      <CheckCircle className="w-4 h-4" /> Approve Attendance Entry
                    </button>
                    <button
                      onClick={() => handleTriggerRefund(selectedBooking.id)}
                      className="w-full bg-rose-500/10 border border-rose-500/20 text-rose-400 hover:bg-rose-500/15 font-semibold py-2.5 rounded-xl text-xs transition flex items-center justify-center gap-1.5"
                    >
                      <XCircle className="w-4 h-4" /> Cancel & Dispatch Refund
                    </button>
                  </>
                )}
                {selectedBooking.status === 'Completed' && (
                  <div className="bg-emerald-500/15 border border-emerald-500/20 rounded-xl p-3 text-emerald-300 text-xs flex items-start gap-2.5">
                    <CheckCircle className="w-4 h-4 mt-0.5 shrink-0" />
                    <p>Attendance registered and entry verified. Swimmer completed active scheduled slot.</p>
                  </div>
                )}
                {selectedBooking.status === 'Cancelled' && (
                  <div className="bg-rose-500/15 border border-rose-500/20 rounded-xl p-3 text-rose-300 text-xs flex items-start gap-2.5">
                    <XCircle className="w-4 h-4 mt-0.5 shrink-0" />
                    <p>Schedules cancelled. {selectedBooking.paymentStatus === 'Refunded' ? `Refund of ₹${selectedBooking.totalPrice} successfully processed in swimmer wallet!` : 'No refunds requested.'}</p>
                  </div>
                )}
              </div>
            </div>
          ) : (
            <div className="text-center py-12 space-y-3">
              <Info className="w-10 h-10 text-slate-500 mx-auto" />
              <h3 className="text-sm font-bold text-slate-300">No Booking Selected</h3>
              <p className="text-xs text-slate-400 max-w-[200px] mx-auto">
                Select are booking row from the roster index sheet to view full swimmer details and execute terminal actions.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

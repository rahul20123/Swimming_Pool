import React, { useState } from 'react';
import { 
  Search, 
  UserPlus, 
  Sliders, 
  ShieldAlert, 
  CheckCircle, 
  Plus, 
  Mail, 
  Phone, 
  CreditCard,
  UserCheck,
  Ban,
  Briefcase,
  Smartphone,
  Sparkles,
  Info
} from 'lucide-react';
import { UserProfile, NotificationLog } from './mockData';

interface UsersTabProps {
  users: UserProfile[];
  setUsers: React.Dispatch<React.SetStateAction<UserProfile[]>>;
  notifications: NotificationLog[];
  setNotifications: React.Dispatch<React.SetStateAction<NotificationLog[]>>;
}

export default function UsersTab({ users, setUsers, notifications, setNotifications }: UsersTabProps) {
  const [search, setSearch] = useState('');
  const [selectedUser, setSelectedUser] = useState<UserProfile | null>(null);
  const [depositAmount, setDepositAmount] = useState('');

  // Filtering users based on search
  const filteredUsers = users.filter(u => 
    u.name.toLowerCase().includes(search.toLowerCase()) ||
    u.email.toLowerCase().includes(search.toLowerCase()) ||
    u.phone.includes(search) ||
    u.role.toLowerCase().includes(search.toLowerCase())
  );

  // Depositing credit balance to user wallet
  const handleDepositWallet = (email: string) => {
    const amt = parseFloat(depositAmount);
    if (!amt || isNaN(amt) || amt <= 0) return;

    setUsers(prev => prev.map(u => {
      if (u.email === email) {
        // Record log notification
        const newLog: NotificationLog = {
          id: notifications.length + 1,
          title: "Wallet Injected Balance 💸",
          message: `Admin transferred ₹${amt} digital wallet credit to ${u.name} (${u.email}).`,
          timestamp: Date.now(),
          isRead: false
        };
        setNotifications([newLog, ...notifications]);
        
        return { ...u, walletBalance: u.walletBalance + amt };
      }
      return u;
    }));

    if (selectedUser && selectedUser.email === email) {
      setSelectedUser(prev => prev ? { ...prev, walletBalance: prev.walletBalance + amt } : null);
    }

    setDepositAmount('');
    alert(`Successfully credited ₹${amt} to user wallet!`);
  };

  // Upgrading/changing roles
  const handleRoleChange = (email: string, nextRole: UserProfile['role']) => {
    let permissions: string[] = ["view_pools", "book_pool", "view_history"];
    if (nextRole === 'admin') {
      permissions = ["booking_management", "user_support", "slot_handling", "attendance_monitoring"];
    } else if (nextRole === 'manager') {
      permissions = ["view_pools", "slot_handling", "attendance_monitoring"];
    } else if (nextRole === 'owner') {
      permissions = ["view_pools", "book_pool", "view_history", "refund_approvals", "pool_management", "staff_assigned"];
    }

    setUsers(prev => prev.map(u => {
      if (u.email === email) {
        return { ...u, role: nextRole, permissions };
      }
      return u;
    }));

    if (selectedUser && selectedUser.email === email) {
      setSelectedUser(prev => prev ? { ...prev, role: nextRole, permissions } : null);
    }
  };

  // Toggle suspension state
  const handleToggleStatus = (email: string) => {
    setUsers(prev => prev.map(u => {
      if (u.email === email) {
        const nextStatus = u.accountStatus === 'Active' ? 'Suspended' : 'Active';
        return { ...u, accountStatus: nextStatus };
      }
      return u;
    }));

    if (selectedUser && selectedUser.email === email) {
      setSelectedUser(prev => prev ? { ...prev, accountStatus: prev.accountStatus === 'Active' ? 'Suspended' : 'Active' } : null);
    }
  };

  const getRoleBadge = (role: string) => {
    switch (role.toLowerCase()) {
      case 'owner': return 'bg-rose-500/10 text-rose-300 border-rose-500/25 font-bold';
      case 'admin': return 'bg-teal-500/10 text-teal-300 border-teal-500/25 font-bold';
      case 'manager': return 'bg-amber-500/10 text-amber-300 border-amber-500/25 font-bold';
      default: return 'bg-slate-500/15 text-slate-300 border-white/5';
    }
  };

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Header section */}
      <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
        <div>
          <h2 className="text-xl md:text-2xl font-bold text-white header-font">Member Database & Security</h2>
          <p className="text-xs text-slate-400 mt-1">Review club registrations, adjust authorization roles, deposit digital wallet balance, or flags accounts.</p>
        </div>
      </div>

      {/* Control row */}
      <div className="flex gap-4 items-center">
        <div className="relative flex-1 max-w-md">
          <Search className="absolute left-3.5 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
          <input
            type="text"
            placeholder="Search by profile name, email, phone, or specific role..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="w-full bg-ocean-850 border border-white/5 rounded-xl pl-10 pr-4 py-2.5 text-xs text-white focus:outline-none focus:border-teal-400"
          />
        </div>
      </div>

      {/* Roster layouts layout */}
      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6 items-start">
        {/* Profiles Table list */}
        <div className="xl:col-span-2 glass-panel rounded-2xl overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full border-collapse text-left text-xs">
              <thead>
                <tr className="border-b border-white/5 text-slate-400 uppercase tracking-widest text-[9px] font-mono bg-ocean-950/40">
                  <th className="py-3 px-4">Member Persona</th>
                  <th className="py-3 px-4">Tier Type</th>
                  <th className="py-3 px-4">Credential Role</th>
                  <th className="py-3 px-4">Wallet Balance</th>
                  <th className="py-3 px-4">Account State</th>
                </tr>
              </thead>
              <tbody>
                {filteredUsers.length === 0 ? (
                  <tr>
                    <td colSpan={5} className="py-12 text-center text-slate-500">
                      No matching user profile accounts found.
                    </td>
                  </tr>
                ) : (
                  filteredUsers.map((u) => (
                    <tr 
                      key={u.email} 
                      className={`
                        border-b border-white/5 hover:bg-white/5 transition duration-150 cursor-pointer
                        ${selectedUser?.email === u.email ? 'bg-teal-500/5' : ''}
                      `}
                      onClick={() => setSelectedUser(u)}
                    >
                      {/* Name & ID card */}
                      <td className="py-4 px-4 flex items-center gap-3">
                        <div className="w-9 h-9 rounded-xl bg-teal-500/10 border border-teal-500/20 text-teal-400 hover:scale-105 transition-transform font-bold text-xs flex items-center justify-center">
                          {u.name.charAt(0)}
                        </div>
                        <div>
                          <p className="font-semibold text-slate-200 text-xs">{u.name}</p>
                          <span className="text-[10px] text-slate-400 block font-mono leading-none mt-1">{u.email}</span>
                        </div>
                      </td>

                      {/* Tier Type */}
                      <td className="py-4 px-4 font-medium text-slate-300">
                        {u.membershipTier}
                        {u.membershipExpiryDays > 0 ? (
                          <span className="text-[9px] font-mono text-teal-400 block mt-0.5">{u.membershipExpiryDays} days remaining</span>
                        ) : (
                          <span className="text-[9px] text-slate-500 block mt-0.5">Inactive / Guest</span>
                        )}
                      </td>

                      {/* Credential Role */}
                      <td className="py-4 px-4">
                        <span className={`text-[10px] uppercase font-mono px-2.5 py-0.5 rounded-full border ${getRoleBadge(u.role)}`}>
                          {u.role}
                        </span>
                      </td>

                      {/* Wallet Balance */}
                      <td className="py-4 px-4 font-mono font-bold text-slate-200">
                        ₹{u.walletBalance.toLocaleString(undefined, { minimumFractionDigits: 2 })}
                      </td>

                      {/* Account State Status */}
                      <td className="py-4 px-4">
                        <span className={`
                          text-[9px] uppercase font-mono px-2 py-0.5 rounded border
                          ${u.accountStatus === 'Active' 
                            ? 'bg-teal-500/10 text-teal-300 border-teal-400/20' 
                            : 'bg-rose-500/15 text-rose-300 border-rose-500/20'
                          }
                        `}>
                          {u.accountStatus}
                        </span>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* Dynamic Detail Side control drawer panel */}
        <div className="glass-panel p-6 rounded-2xl space-y-5 sticky top-24 border border-teal-500/10 shadow-lg relative overflow-hidden">
          {selectedUser ? (
            <div className="space-y-5 animate-fade-in text-xs">
              <div className="flex items-center justify-between border-b border-white/5 pb-3.5">
                <div className="flex items-center gap-2.5">
                  <div className="w-10 h-10 rounded-2xl bg-teal-500/15 text-teal-400 border border-teal-500/20 font-bold flex items-center justify-center text-sm shadow-md">
                    {selectedUser.name.charAt(0)}
                  </div>
                  <div>
                    <h3 className="font-bold text-slate-100 text-sm leading-none">{selectedUser.name}</h3>
                    <span className="text-[10px] font-mono text-slate-400 mt-1.5 block">{selectedUser.membershipTier}</span>
                  </div>
                </div>
                <span className={`text-[9px] uppercase font-mono px-2 py-0.5 rounded border ${selectedUser.accountStatus === 'Active' ? 'bg-teal-500/10 text-teal-400 border-teal-500/25' : 'bg-rose-500/20 text-rose-300 border-rose-500/30'}`}>
                  {selectedUser.accountStatus}
                </span>
              </div>

              {/* Basic credentials list info */}
              <div className="bg-slate-950/40 p-3 rounded-xl border border-white/5 space-y-2 font-mono">
                <div className="flex items-center gap-2 text-slate-300">
                  <Mail className="w-3.5 h-3.5 text-slate-400" />
                  <span>{selectedUser.email}</span>
                </div>
                <div className="flex items-center gap-2 text-slate-300">
                  <Phone className="w-3.5 h-3.5 text-slate-400" />
                  <span>{selectedUser.phone}</span>
                </div>
                <div className="flex items-center gap-2 text-slate-300">
                  <Smartphone className="w-3.5 h-3.5 text-slate-400" />
                  <span>Last: {selectedUser.loginDevice}</span>
                </div>
              </div>

              {/* Wallet actions configuration */}
              <div className="space-y-2 border-t border-white/5 pt-3.5">
                <span className="text-[10px] uppercase font-bold text-teal-400 tracking-wider font-mono flex items-center gap-1">
                  <CreditCard className="w-3.5 h-3.5" /> Deposit Digital Wallet Credits
                </span>
                <div className="flex gap-2">
                  <input
                    type="number"
                    value={depositAmount}
                    placeholder="e.g. 500"
                    onChange={(e) => setDepositAmount(e.target.value)}
                    className="flex-1 bg-slate-950/80 border border-white/10 rounded-xl px-3.5 text-white placeholder-slate-600 focus:outline-none focus:border-teal-400"
                  />
                  <button
                    onClick={() => handleDepositWallet(selectedUser.email)}
                    className="bg-teal-500 hover:bg-teal-400 text-slate-950 rounded-xl px-3.5 py-2.5 font-bold transition flex items-center gap-1 shadow-md"
                  >
                    <Plus className="w-4 h-4" /> Deposit
                  </button>
                </div>
              </div>

              {/* Role adjustment control section */}
              <div className="space-y-2 border-t border-white/5 pt-3.5">
                <span className="text-[10px] uppercase font-bold text-amber-400 tracking-wider font-mono flex items-center gap-1">
                  <Briefcase className="w-3.5 h-3.5" /> Modify Operational Authorization
                </span>
                <div className="grid grid-cols-2 gap-2">
                  {(['owner', 'admin', 'manager', 'swimmer'] as const).map((role) => {
                    const active = selectedUser.role === role;
                    return (
                      <button
                        key={role}
                        onClick={() => handleRoleChange(selectedUser.email, role)}
                        className={`
                          py-2 rounded-xl border text-[10px] font-mono uppercase tracking-wider transition font-medium
                          ${active 
                            ? 'bg-amber-500/10 text-amber-300 border-amber-500/35 font-bold shadow-md' 
                            : 'bg-slate-950/20 text-slate-400 border-white/5 hover:text-white'
                          }
                        `}
                      >
                        {role}
                      </button>
                    );
                  })}
                </div>
              </div>

              {/* Status flags section */}
              <div className="space-y-2 border-t border-white/5 pt-3.5">
                {selectedUser.accountStatus === 'Active' ? (
                  <button
                    onClick={() => handleToggleStatus(selectedUser.email)}
                    className="w-full bg-rose-500/10 border border-rose-500/25 hover:bg-rose-500/15 text-rose-400 py-2.5 rounded-xl font-bold transition flex items-center justify-center gap-2"
                  >
                    <Ban className="w-4 h-4" /> Suspend Swimmer Account
                  </button>
                ) : (
                  <button
                    onClick={() => handleToggleStatus(selectedUser.email)}
                    className="w-full bg-teal-500/10 border border-teal-500/25 hover:bg-teal-500/15 text-teal-300 py-2.5 rounded-xl font-bold transition flex items-center justify-center gap-2"
                  >
                    <UserCheck className="w-4 h-4" /> Lift Suspension State
                  </button>
                )}
              </div>
            </div>
          ) : (
            <div className="text-center py-12 space-y-3">
              <ShieldAlert className="w-10 h-10 text-slate-500 mx-auto" />
              <h3 className="text-sm font-bold text-slate-300">No Account Selected</h3>
              <p className="text-xs text-slate-400 max-w-[200px] mx-auto">
                Select are user profile row from the central database roster index sheet to examine permissions and adjust wallet tokens.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

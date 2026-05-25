import React from 'react';
import { 
  TrendingUp, 
  Calendar, 
  Users, 
  Percent, 
  Activity, 
  Clock, 
  DollarSign, 
  Star,
  MapPin,
  Waves
} from 'lucide-react';
import { Pool, Booking, UserProfile } from './mockData';

interface AnalyticsTabProps {
  pools: Pool[];
  bookings: Booking[];
  users: UserProfile[];
}

export default function AnalyticsTab({ pools, bookings, users }: AnalyticsTabProps) {
  // Aggregate Metrics
  const activeBookings = bookings.filter(b => b.status === 'Confirmed' || b.status === 'Completed');
  const totalRevenue = activeBookings.reduce((sum, b) => sum + b.totalPrice, 0);
  const totalBookingsCount = bookings.length;
  const activeMembersCount = users.filter(u => u.membershipTier !== 'Guest').length;
  const avgOccupancyRate = 78; // Aggregated static stat percentage

  // Daily revenue calculations (mock SVG line path data generation)
  const revenueTrend = [
    { day: 'Mon', amount: 840 },
    { day: 'Tue', amount: 1250 },
    { day: 'Wed', amount: 950 },
    { day: 'Thu', amount: 1540 },
    { day: 'Fri', amount: 1800 },
    { day: 'Sat', amount: 2300 },
    { day: 'Sun', amount: totalRevenue + 300 } // Dynamic linking
  ];

  // Calculate SVG curve coordinates for a 500x120 viewBox
  const maxAmount = 2500;
  const chartPoints = revenueTrend.map((item, idx) => {
    const x = 30 + idx * 70;
    const y = 100 - (item.amount / maxAmount) * 80;
    return { x, y, day: item.day, amount: item.amount };
  });

  const linePath = chartPoints.reduce((path, p, idx) => {
    return path + `${idx === 0 ? 'M' : 'L'} ${p.x} ${p.y}`;
  }, '');

  const areaPath = linePath + ` L ${chartPoints[chartPoints.length - 1].x} 110 L ${chartPoints[0].x} 110 Z`;

  // Pool analysis dynamic calculated properties
  const getPoolRevenue = (poolId: number) => {
    return bookings
      .filter(b => b.poolId === poolId && (b.status === 'Confirmed' || b.status === "Completed"))
      .reduce((sum, b) => sum + b.totalPrice, 0);
  };

  const getPoolBookingCount = (poolId: number) => {
    return bookings.filter(b => b.poolId === poolId).length;
  };

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Metrics Banner */}
      <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
        <div>
          <h2 className="text-xl md:text-2xl font-bold text-white header-font">Dashboard Analytics</h2>
          <p className="text-xs text-slate-400 mt-1">Real-time swimming pool usage and economic revenue trackers.</p>
        </div>
        <div className="flex gap-2.5">
          <span className="text-[10px] px-2.5 py-1 bg-teal-500/10 text-teal-300 font-mono rounded-lg border border-teal-500/10">
            System Live Tracker
          </span>
          <span className="text-[10px] px-2.5 py-1 bg-ocean-850 text-slate-400 font-mono rounded-lg border border-white/5">
            Snapshot Updated Just Now
          </span>
        </div>
      </div>

      {/* KPI Stats Cards - Responsive Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {/* Metric 1 */}
        <div className="glass-panel glass-panel-hover p-5 rounded-2xl flex items-center justify-between">
          <div className="space-y-2">
            <span className="text-xs font-medium text-slate-400">Total System Revenue</span>
            <div className="flex items-baseline gap-1.5">
              <span className="text-2xl font-extrabold text-white">₹{totalRevenue.toLocaleString()}</span>
              <span className="text-[10px] font-semibold text-teal-400 flex items-center gap-0.5">
                <TrendingUp className="w-3 h-3" /> +14.8%
              </span>
            </div>
            <p className="text-[10px] text-slate-500">Includes single bookings + memberships</p>
          </div>
          <div className="p-3 bg-gradient-to-tr from-teal-500/15 to-transparent rounded-xl border border-teal-500/20 text-teal-400">
            <DollarSign className="w-6 h-6" />
          </div>
        </div>

        {/* Metric 2 */}
        <div className="glass-panel glass-panel-hover p-5 rounded-2xl flex items-center justify-between">
          <div className="space-y-2">
            <span className="text-xs font-medium text-slate-400">Total Scheduled Slots</span>
            <div className="flex items-baseline gap-1.5">
              <span className="text-2xl font-extrabold text-white">{totalBookingsCount}</span>
              <span className="text-[10px] font-semibold text-teal-400 flex items-center gap-0.5">
                <Calendar className="w-3 h-3" /> +8.2%
              </span>
            </div>
            <p className="text-[10px] text-slate-500">Live, attended, and cancelled logs</p>
          </div>
          <div className="p-3 bg-gradient-to-tr from-sky-500/15 to-transparent rounded-xl border border-sky-500/20 text-sky-400">
            <Activity className="w-6 h-6" />
          </div>
        </div>

        {/* Metric 3 */}
        <div className="glass-panel glass-panel-hover p-5 rounded-2xl flex items-center justify-between">
          <div className="space-y-2">
            <span className="text-xs font-medium text-slate-400">Registered Club Members</span>
            <div className="flex items-baseline gap-1.5">
              <span className="text-2xl font-extrabold text-white">{activeMembersCount}</span>
              <span className="text-[10px] font-semibold text-teal-400 flex items-center gap-0.5">
                <Users className="w-3 h-3" /> +3 New
              </span>
            </div>
            <p className="text-[10px] text-slate-500">Standard & Children monthly tiers</p>
          </div>
          <div className="p-3 bg-gradient-to-tr from-indigo-500/15 to-transparent rounded-xl border border-indigo-500/20 text-indigo-400">
            <Users className="w-6 h-6" />
          </div>
        </div>

        {/* Metric 4 */}
        <div className="glass-panel glass-panel-hover p-5 rounded-2xl flex items-center justify-between">
          <div className="space-y-2">
            <span className="text-xs font-medium text-slate-400">Avg. Pool Occupancy</span>
            <div className="flex items-baseline gap-1.5">
              <span className="text-2xl font-extrabold text-white">{avgOccupancyRate}%</span>
              <span className="text-[10px] font-semibold text-teal-400 flex items-center gap-0.5">
                <Percent className="w-3 h-3" /> Peak Active
              </span>
            </div>
            <p className="text-[10px] text-slate-500">Dynamic ratio based on pool capacity</p>
          </div>
          <div className="p-3 bg-gradient-to-tr from-teal-500/15 to-transparent rounded-xl border border-teal-500/20 text-teal-400">
            <Clock className="w-6 h-6" />
          </div>
        </div>
      </div>

      {/* Charts Section */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* SVG Revenue Line Chart Card */}
        <div className="lg:col-span-2 glass-panel p-6 rounded-2xl space-y-4">
          <div className="flex items-center justify-between border-b border-white/5 pb-4">
            <div>
              <h3 className="text-sm font-bold text-slate-100 flex items-center gap-2">
                <TrendingUp className="w-4 h-4 text-teal-400" /> Revenue Growth Index (INR)
              </h3>
              <p className="text-[11px] text-slate-400 mt-0.5">Evaluated weekly trajectory of pool bookings</p>
            </div>
            <div className="flex gap-2">
              <span className="w-3 h-3 rounded-full bg-teal-400 inline-block align-middle my-auto" />
              <span className="text-[10px] font-mono font-medium text-slate-300">Revenue (₹)</span>
            </div>
          </div>

          <div className="relative pt-4">
            {/* SVG Visual Canvas */}
            <svg viewBox="0 0 500 120" className="w-full overflow-visible drop-shadow-lg">
              <defs>
                <linearGradient id="chartGradient" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor="#2dd4bf" stopOpacity="0.25" />
                  <stop offset="100%" stopColor="#2dd4bf" stopOpacity="0.00" />
                </linearGradient>
              </defs>

              {/* Grid Lines */}
              <line x1="30" y1="20" x2="450" y2="20" stroke="rgba(255,255,255,0.03)" strokeWidth="1" strokeDasharray="3 3" />
              <line x1="30" y1="50" x2="450" y2="50" stroke="rgba(255,255,255,0.03)" strokeWidth="1" strokeDasharray="3 3" />
              <line x1="30" y1="80" x2="450" y2="80" stroke="rgba(255,255,255,0.03)" strokeWidth="1" strokeDasharray="3 3" />
              <line x1="30" y1="110" x2="450" y2="110" stroke="rgba(255,255,255,0.08)" strokeWidth="1" />

              {/* Gradient Shaded Area */}
              <path d={areaPath} fill="url(#chartGradient)" />

              {/* Core Revenue Trend Path */}
              <path d={linePath} fill="none" stroke="#2dd4bf" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round" />

              {/* Data Node Circles */}
              {chartPoints.map((point, idx) => (
                <g key={idx} className="group cursor-pointer">
                  <circle 
                    cx={point.x} 
                    cy={point.y} 
                    r="4" 
                    fill="#040d15" 
                    stroke="#2dd4bf" 
                    strokeWidth="2" 
                    className="transition-transform duration-200 hover:scale-150"
                  />
                  {/* Hover tooltips */}
                  <text 
                    x={point.x} 
                    y={point.y - 10} 
                    textAnchor="middle" 
                    fill="#2dd4bf" 
                    fontSize="8" 
                    fontWeight="bold" 
                    className="opacity-0 group-hover:opacity-100 transition-opacity duration-200"
                  >
                    ₹{point.amount}
                  </text>
                </g>
              ))}

              {/* Day Labels on X Axis */}
              {chartPoints.map((point, idx) => (
                <text 
                  key={idx} 
                  x={point.x} 
                  y="120" 
                  textAnchor="middle" 
                  fill="rgba(148,163,184,0.6)" 
                  fontSize="8.5" 
                  fontFamily="monospace"
                >
                  {point.day}
                </text>
              ))}
            </svg>
          </div>
        </div>

        {/* Hour Slot Distribution Load Chart */}
        <div className="glass-panel p-6 rounded-2xl flex flex-col justify-between">
          <div className="space-y-1">
            <h3 className="text-sm font-bold text-slate-100 flex items-center gap-2">
              <Clock className="w-4 h-4 text-cyan-400" /> Slot Activity Index
            </h3>
            <p className="text-[11px] text-slate-400">Peak hour booking capacity load</p>
          </div>

          <div className="space-y-3.5 mt-4">
            <div>
              <div className="flex items-center justify-between text-xs mb-1">
                <span className="text-slate-300 font-medium">Morning (06:00 AM - 10:00 AM)</span>
                <span className="text-teal-400 font-bold">85% Capacity</span>
              </div>
              <div className="w-full bg-slate-950/80 rounded-full h-2 border border-white/5 overflow-hidden">
                <div className="bg-gradient-to-r from-teal-500 to-cyan-400 h-2 rounded-full glow-teal transition-all duration-500" style={{ width: '85%' }} />
              </div>
            </div>

            <div>
              <div className="flex items-center justify-between text-xs mb-1">
                <span className="text-slate-300 font-medium">Mid-Day (11:00 AM - 03:00 PM)</span>
                <span className="text-sky-400 font-bold">45% Capacity</span>
              </div>
              <div className="w-full bg-slate-950/80 rounded-full h-2 border border-white/5 overflow-hidden">
                <div className="bg-sky-500 h-2 rounded-full transition-all duration-500" style={{ width: '45%' }} />
              </div>
            </div>

            <div>
              <div className="flex items-center justify-between text-xs mb-1">
                <span className="text-slate-300 font-medium">Evening (04:00 PM - 08:00 PM)</span>
                <span className="text-teal-300 font-bold">92% Capacity</span>
              </div>
              <div className="w-full bg-slate-950/80 rounded-full h-2 border border-white/5 overflow-hidden">
                <div className="bg-gradient-to-r from-teal-400 to-emerald-400 h-2 rounded-full glow-teal transition-all duration-500" style={{ width: '92%' }} />
              </div>
            </div>

            <div>
              <div className="flex items-center justify-between text-xs mb-1">
                <span className="text-slate-300 font-medium">Night Slot (08:00 PM+)</span>
                <span className="text-purple-400 font-bold">70% Capacity</span>
              </div>
              <div className="w-full bg-slate-950/80 rounded-full h-2 border border-white/5 overflow-hidden">
                <div className="bg-purple-500 h-2 rounded-full transition-all duration-500" style={{ width: '70%' }} />
              </div>
            </div>
          </div>

          <div className="text-[10px] text-slate-500 flex items-center gap-1 mt-4 italic">
            <span>* Recommended Action: Push off-peak discounts around 1:00 PM.</span>
          </div>
        </div>
      </div>

      {/* Pool breakdown table lists */}
      <div className="glass-panel p-6 rounded-2xl space-y-4">
        <div>
          <h3 className="text-sm font-bold text-slate-100 flex items-center gap-2">
            <Waves className="w-4 h-4 text-teal-400" /> Active Swimming Facilities Overview
          </h3>
          <p className="text-[11px] text-slate-400 mt-0.5">Aggregate performance parameters across pools</p>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full min-w-[700px] border-collapse text-left text-xs bg-slate-950/25">
            <thead>
              <tr className="border-b border-white/5 text-slate-400 uppercase tracking-widest text-[9px] font-mono">
                <th className="py-3 px-4">Pool Name</th>
                <th className="py-3 px-4">Location</th>
                <th className="py-3 px-4">Pricing</th>
                <th className="py-3 px-4">Current Reviews</th>
                <th className="py-3 px-4">Bookings Load</th>
                <th className="py-3 px-4 text-right">Revenue Yield</th>
              </tr>
            </thead>
            <tbody>
              {pools.map((pool) => {
                const bCount = getPoolBookingCount(pool.id);
                const revenue = getPoolRevenue(pool.id);
                return (
                  <tr key={pool.id} className="border-b border-white/5 hover:bg-white/5 transition duration-150">
                    <td className="py-3.5 px-4 font-semibold text-slate-200">{pool.name}</td>
                    <td className="py-3.5 px-4 text-slate-400 flex items-center gap-1">
                      <MapPin className="w-3.5 h-3.5 text-teal-400" /> {pool.location}
                    </td>
                    <td className="py-3.5 px-4 text-slate-300 font-mono">₹{pool.pricePerHour}/hr</td>
                    <td className="py-3.5 px-4">
                      <div className="flex items-center gap-1 text-amber-400 font-bold">
                        <Star className="w-3.5 h-3.5 fill-current" /> {pool.rating}
                      </div>
                    </td>
                    <td className="py-3.5 px-4 text-slate-300 font-mono">{bCount} total</td>
                    <td className="py-3.5 px-4 font-bold text-teal-300 font-mono text-right">₹{revenue.toLocaleString()}</td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}

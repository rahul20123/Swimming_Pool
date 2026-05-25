import React, { useState } from 'react';
import { 
  Plus, 
  MapPin, 
  Clock, 
  DollarSign, 
  Edit3, 
  Sparkles, 
  Info,
  Sliders,
  Check,
  Trash2,
  Waves
} from 'lucide-react';
import { Pool } from './mockData';

interface PoolsTabProps {
  pools: Pool[];
  setPools: React.Dispatch<React.SetStateAction<Pool[]>>;
}

export default function PoolsTab({ pools, setPools }: PoolsTabProps) {
  const [showAddModal, setShowAddModal] = useState(false);
  const [editingPool, setEditingPool] = useState<Pool | null>(null);

  // Form Fields State
  const [name, setName] = useState('');
  const [location, setLocation] = useState('');
  const [description, setDescription] = useState('');
  const [price, setPrice] = useState('');
  const [features, setFeatures] = useState<string[]>([]);
  const [slots, setSlots] = useState<string[]>([]);
  const [imageUrl, setImageUrl] = useState('');

  // Feature choices & timeslot choices
  const availableFeatures = ["Heated", "Lanes", "Kids Area", "Slides", "Jacuzzi", "Gym access", "Coaching Available", "Pool Side Café"];
  const standardSlots = ["06:00 AM", "08:00 AM", "10:00 AM", "12:00 PM", "02:00 PM", "04:00 PM", "06:00 PM", "08:00 PM"];

  const openAddModal = () => {
    setEditingPool(null);
    setName('');
    setLocation('');
    setDescription('');
    setPrice('');
    setFeatures(["Heated"]);
    setSlots(["08:00 AM", "10:00 AM", "04:00 PM"]);
    setImageUrl('https://images.unsplash.com/photo-1576013551627-0cc20b96c2a7?q=80&w=600');
    setShowAddModal(true);
  };

  const openEditModal = (pool: Pool) => {
    setEditingPool(pool);
    setName(pool.name);
    setLocation(pool.location);
    setDescription(pool.description);
    setPrice(pool.pricePerHour.toString());
    setFeatures(pool.features);
    setSlots(pool.availableSlots);
    setImageUrl(pool.imageUrl);
    setShowAddModal(true);
  };

  const toggleFeature = (feat: string) => {
    setFeatures(prev => 
      prev.includes(feat) ? prev.filter(f => f !== feat) : [...prev, feat]
    );
  };

  const toggleSlot = (slot: string) => {
    setSlots(prev => 
      prev.includes(slot) ? prev.filter(s => s !== slot) : [...prev, slot]
    );
  };

  const handleSavePool = (e: React.FormEvent) => {
    e.preventDefault();
    if (!name || !location || !price || slots.length === 0) return;

    if (editingPool) {
      // Edit
      setPools(prev => prev.map(p => {
        if (p.id === editingPool.id) {
          return {
            ...p,
            name,
            location,
            description,
            pricePerHour: parseFloat(price),
            features,
            availableSlots: slots,
            imageUrl: imageUrl || 'https://images.unsplash.com/photo-1576013551627-0cc20b96c2a7?q=80&w=600'
          };
        }
        return p;
      }));
    } else {
      // Add New
      const newPool: Pool = {
        id: pools.length + 1,
        name,
        location,
        description,
        pricePerHour: parseFloat(price),
        rating: 4.5,
        features,
        availableSlots: slots,
        imageUrl: imageUrl || 'https://images.unsplash.com/photo-1576013551627-0cc20b96c2a7?q=80&w=600'
      };
      setPools([...pools, newPool]);
    }
    setShowAddModal(false);
  };

  const handleDeletePool = (id: number) => {
    if (confirm("Are you sure you want to suspend/decommission this swimming pool? This cannot be undone.")) {
      setPools(prev => prev.filter(p => p.id !== id));
    }
  };

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Tab Header */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-xl md:text-2xl font-bold text-white header-font">Swimming Pool Assets</h2>
          <p className="text-xs text-slate-400 mt-1">Configure active swimming facilities, operational slots, and hourly rates.</p>
        </div>
        <button
          onClick={openAddModal}
          className="bg-gradient-to-r from-teal-500 to-cyan-400 text-slate-950 px-4.5 py-2.5 rounded-xl text-xs font-bold hover:opacity-95 transition flex items-center gap-1.5 shadow-lg glow-teal"
        >
          <Plus className="w-4.5 h-4.5" /> Commission New Pool
        </button>
      </div>

      {/* Pools Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {pools.map((p) => (
          <div key={p.id} className="glass-panel overflow-hidden rounded-2xl flex flex-col justify-between border-white/5 relative group transition-all duration-300 hover:border-teal-500/25 hover:shadow-2xl">
            {/* Image Overlay Header */}
            <div className="h-44 w-full relative overflow-hidden bg-ocean-950/40">
              <picture>
                <img 
                  src={p.imageUrl} 
                  alt={p.name} 
                  className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500 opacity-80"
                />
              </picture>
              <div className="absolute inset-0 bg-gradient-to-t from-ocean-900 via-transparent to-transparent" />
              <div className="absolute top-4 right-4 bg-teal-500/90 text-slate-950 px-3 py-1 text-[10px] font-bold uppercase rounded-lg font-mono">
                ₹{p.pricePerHour}/HR
              </div>
            </div>

            {/* Form details content */}
            <div className="p-5 flex-1 space-y-4">
              <div className="space-y-1">
                <h3 className="font-bold text-base text-slate-100">{p.name}</h3>
                <p className="text-xs text-slate-400 flex items-center gap-1.5"><MapPin className="w-3.5 h-3.5 text-teal-400" /> {p.location}</p>
              </div>

              <p className="text-[11px] text-slate-400 leading-relaxed line-clamp-2">{p.description}</p>

              {/* Feature Tags list */}
              <div className="space-y-1.5">
                <span className="text-[10px] uppercase font-bold text-slate-500 tracking-wider font-mono">Pool Amenities</span>
                <div className="flex flex-wrap gap-1">
                  {p.features.map((feat, idx) => (
                    <span key={idx} className="text-[9px] px-2 py-0.5 rounded-md bg-ocean-850 border border-white/5 text-slate-300">
                      {feat}
                    </span>
                  ))}
                </div>
              </div>

              {/* Slot Tags summary */}
              <div className="space-y-1.5">
                <span className="text-[10px] uppercase font-bold text-slate-500 tracking-wider font-mono">Available Slots ({p.availableSlots.length})</span>
                <div className="flex flex-wrap gap-1 leading-none">
                  {p.availableSlots.map((slot, idx) => (
                    <span key={idx} className="text-[9px] px-2 py-0.5 rounded-md bg-teal-500/10 text-teal-300 border border-teal-500/10 font-mono">
                      {slot.replace(' AM', 'A').replace(' PM', 'P')}
                    </span>
                  ))}
                </div>
              </div>
            </div>

            {/* Bottom Actions footer */}
            <div className="px-5 py-4 border-t border-white/5 bg-ocean-950/30 flex justify-between gap-4">
              <button
                onClick={() => openEditModal(p)}
                className="flex-1 bg-ocean-850 hover:bg-ocean-800 border border-white/5 hover:border-teal-400/20 text-slate-200 py-2 rounded-xl text-xs font-semibold flex items-center justify-center gap-1.5 transition"
              >
                <Edit3 className="w-3.5 h-3.5" /> Edit Asset config
              </button>
              <button
                onClick={() => handleDeletePool(p.id)}
                className="p-2 border border-rose-500/10 hover:border-rose-500/30 bg-rose-500/5 hover:bg-rose-500/10 text-rose-400 rounded-xl transition"
                title="Decommission Pool"
              >
                <Trash2 className="w-4 h-4" />
              </button>
            </div>
          </div>
        ))}
      </div>

      {/* Commissioners Modals (Add / Edit) */}
      {showAddModal && (
        <div className="fixed inset-0 bg-black/75 backdrop-blur-md z-99 flex items-center justify-center p-4">
          <div className="glass-panel max-w-lg w-full rounded-2xl border border-teal-500/20 overflow-hidden shadow-2xl animate-fade-in max-h-[90vh] flex flex-col">
            <div className="p-5.5 border-b border-white/5 flex items-center gap-2">
              <div className="p-2 bg-teal-500/15 text-teal-400 font-bold rounded-lg border border-teal-500/20">
                <Waves className="w-5 h-5" />
              </div>
              <div>
                <h3 className="text-sm font-bold text-white uppercase tracking-wider">{editingPool ? "Configure Pool Asset" : "Assemble Swimming Asset"}</h3>
                <p className="text-[10px] text-slate-400 mt-0.5 font-mono">Ensure all settings align with regulatory specifications.</p>
              </div>
            </div>

            <form onSubmit={handleSavePool} className="p-6 space-y-4 overflow-y-auto flex-1 text-xs">
              {/* Pool Name & Location Row */}
              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label className="text-slate-400 font-medium font-mono">Official Pool Name</label>
                  <input
                    type="text"
                    required
                    value={name}
                    placeholder="e.g. Olympic Standard"
                    onChange={(e) => setName(e.target.value)}
                    className="w-full bg-slate-950/80 border border-white/10 rounded-xl px-3.5 py-2.5 text-white placeholder-slate-600 focus:outline-none focus:border-teal-400"
                  />
                </div>
                <div className="space-y-1.5">
                  <label className="text-slate-400 font-medium font-mono">Location Segment</label>
                  <input
                    type="text"
                    required
                    value={location}
                    placeholder="e.g. Active Zone B"
                    onChange={(e) => setLocation(e.target.value)}
                    className="w-full bg-slate-950/80 border border-white/10 rounded-xl px-3.5 py-2.5 text-white placeholder-slate-600 focus:outline-none focus:border-teal-400"
                  />
                </div>
              </div>

              {/* Description box */}
              <div className="space-y-1.5">
                <label className="text-slate-400 font-medium font-mono">Facility Description</label>
                <textarea
                  rows={2}
                  value={description}
                  placeholder="Review brief descriptive features..."
                  onChange={(e) => setDescription(e.target.value)}
                  className="w-full bg-slate-950/80 border border-white/10 rounded-xl px-3.5 py-2.5 text-white placeholder-slate-600 focus:outline-none focus:border-teal-400 resize-none"
                />
              </div>

              {/* Price Row & Image Link */}
              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label className="text-slate-400 font-medium font-mono">Hourly Price Rate (INR/₹)</label>
                  <input
                    type="number"
                    required
                    value={price}
                    placeholder="250"
                    onChange={(e) => setPrice(e.target.value)}
                    className="w-full bg-slate-950/80 border border-white/10 rounded-xl px-3.5 py-2.5 text-white placeholder-slate-600 focus:outline-none focus:border-teal-400"
                  />
                </div>
                <div className="space-y-1.5">
                  <label className="text-slate-400 font-medium font-mono">Preview Image Address</label>
                  <input
                    type="text"
                    value={imageUrl}
                    placeholder="https://..."
                    onChange={(e) => setImageUrl(e.target.value)}
                    className="w-full bg-slate-950/80 border border-white/10 rounded-xl px-3.5 py-2.5 text-white placeholder-slate-600 focus:outline-none focus:border-teal-400"
                  />
                </div>
              </div>

              {/* Amenities multi toggle chips */}
              <div className="space-y-1.5">
                <span className="text-slate-400 font-medium font-mono block">Designated Water Amenities (Multiple)</span>
                <div className="flex flex-wrap gap-1.5">
                  {availableFeatures.map((feat, idx) => {
                    const selected = features.includes(feat);
                    return (
                      <button
                        key={idx}
                        type="button"
                        onClick={() => toggleFeature(feat)}
                        className={`
                          px-3 py-1.5 rounded-lg border text-[11px] font-medium transition flex items-center gap-1
                          ${selected 
                            ? 'bg-teal-500/10 text-teal-300 border-teal-500/30' 
                            : 'bg-slate-950/20 text-slate-400 border-white/5 hover:text-white'
                          }
                        `}
                      >
                        {selected && <Check className="w-3.5 h-3.5" />} {feat}
                      </button>
                    );
                  })}
                </div>
              </div>

              {/* Slots select tags */}
              <div className="space-y-1.5">
                <span className="text-slate-400 font-medium font-mono block">Operational Active Hours (Multiple)</span>
                <div className="flex flex-wrap gap-1.5">
                  {standardSlots.map((slot, idx) => {
                    const selected = slots.includes(slot);
                    return (
                      <button
                        key={idx}
                        type="button"
                        onClick={() => toggleSlot(slot)}
                        className={`
                          px-2 py-1.5 rounded-lg border text-[10px] font-mono font-medium transition flex items-center gap-1
                          ${selected 
                            ? 'bg-cyan-500/15 text-cyan-300 border-cyan-500/30' 
                            : 'bg-slate-950/20 text-slate-400 border-white/5 hover:text-white'
                          }
                        `}
                      >
                        {slot}
                      </button>
                    );
                  })}
                </div>
              </div>

              {/* Footer buttons row */}
              <div className="flex gap-3 pt-4 border-t border-white/5">
                <button
                  type="button"
                  onClick={() => setShowAddModal(false)}
                  className="flex-1 bg-ocean-850 hover:bg-ocean-800 border border-white/5 py-2.5 rounded-xl text-slate-300 transition"
                >
                  Close Dialogue
                </button>
                <button
                  type="submit"
                  className="flex-1 bg-gradient-to-r from-teal-500 to-cyan-400 text-slate-950 font-bold py-2.5 rounded-xl transition shadow-lg glow-teal"
                >
                  Save Active Layout
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export interface Pool {
  id: number;
  name: string;
  location: string;
  description: string;
  pricePerHour: number;
  rating: number;
  features: string[];
  availableSlots: string[];
  imageUrl: string;
}

export interface Booking {
  id: number;
  poolId: number;
  poolName: string;
  bookingDate: string;
  timeSlot: string;
  userEmail: string;
  userName: string;
  userPhone: string;
  isGroupBooking: boolean;
  groupSize: number;
  totalPrice: number;
  status: 'Confirmed' | 'Completed' | 'Cancelled';
  paymentStatus: 'Paid' | 'Pending' | 'Refunded';
  paymentMethod: 'Wallet' | 'Card';
  bookingType: 'Single' | 'Group' | 'Member Single' | 'Member Group';
  timestamp: number;
}

export interface UserProfile {
  email: string;
  name: string;
  phone: string;
  membershipTier: 'Guest' | 'Standard Monthly' | 'Children Monthly';
  membershipExpiryDays: number;
  walletBalance: number;
  membershipSlot: string | null;
  role: 'owner' | 'admin' | 'manager' | 'swimmer';
  permissions: string[];
  loginDevice: string;
  lastLogin: number;
  accountStatus: 'Active' | 'Suspended';
}

export interface NotificationLog {
  id: number;
  title: string;
  message: string;
  timestamp: number;
  isRead: boolean;
}

export const initialPools: Pool[] = [
  {
    id: 1,
    name: "Olympic Standard Pool",
    location: "Sector 4, Main Club Grounds",
    description: "Olympic-sized temperature-controlled pool with designated lane ropes, suitable for active training and standard swim exercises.",
    pricePerHour: 250.0,
    rating: 4.8,
    features: ["Heated", "Lanes", "Coaching Available", "Shower Rooms"],
    availableSlots: ["06:00 AM", "08:00 AM", "10:00 AM", "12:00 PM", "02:00 PM", "04:00 PM", "06:00 PM", "08:00 PM"],
    imageUrl: "https://images.unsplash.com/photo-1519766304817-4f37bda74a27?q=80&w=600"
  },
  {
    id: 2,
    name: "Splash Royale Kids Zone",
    location: "Wing B, Recreational Arena",
    description: "Shallow, safe, and exciting mini-theme water park layout for kids as well as family recreational activities. Equipped with slides.",
    pricePerHour: 150.0,
    rating: 4.5,
    features: ["Kids Area", "Slides", "Life Guards", "Pool Side Café"],
    availableSlots: ["09:00 AM", "11:00 AM", "01:00 PM", "03:00 PM", "05:00 PM", "07:00 PM"],
    imageUrl: "https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?q=80&w=600"
  },
  {
    id: 3,
    name: "Infinite Calm Horizon Pool",
    location: "Rooftop Terrace, Penthouse Suite",
    description: "Premium infinity edge sky pool looking out onto urban skylines. Fitted with ambient lighting and continuous heated waves.",
    pricePerHour: 400.0,
    rating: 4.9,
    features: ["Heated", "Rooftop infinity", "Premium Lounge", "Jacuzzi", "Wi-Fi"],
    availableSlots: ["07:00 AM", "10:00 AM", "01:00 PM", "04:00 PM", "07:00 PM", "09:00 PM"],
    imageUrl: "https://images.unsplash.com/photo-1576013551627-0cc20b96c2a7?q=80&w=600"
  }
];

export const initialBookings: Booking[] = [
  {
    id: 101,
    poolId: 1,
    poolName: "Olympic Standard Pool",
    bookingDate: "2026-05-24",
    timeSlot: "08:00 AM",
    userEmail: "rahulraj.kumar65@gmail.com",
    userName: "Rahul Raj",
    userPhone: "+91 9876543210",
    isGroupBooking: false,
    groupSize: 1,
    totalPrice: 250.0,
    status: "Confirmed",
    paymentStatus: "Paid",
    paymentMethod: "Wallet",
    bookingType: "Single",
    timestamp: Date.now() - 3600000 * 2
  },
  {
    id: 102,
    poolId: 3,
    poolName: "Infinite Calm Horizon Pool",
    bookingDate: "2026-05-24",
    timeSlot: "07:00 PM",
    userEmail: "shreya.singh@gmail.com",
    userName: "Shreya Singh",
    userPhone: "+91 8765432109",
    isGroupBooking: true,
    groupSize: 3,
    totalPrice: 1200.0,
    status: "Confirmed",
    paymentStatus: "Paid",
    paymentMethod: "Card",
    bookingType: "Group",
    timestamp: Date.now() - 3600000 * 5
  },
  {
    id: 103,
    poolId: 2,
    poolName: "Splash Royale Kids Zone",
    bookingDate: "2026-05-23",
    timeSlot: "03:00 PM",
    userEmail: "amit.sharma@example.com",
    userName: "Amit Sharma",
    userPhone: "+91 7654321098",
    isGroupBooking: true,
    groupSize: 4,
    totalPrice: 600.0,
    status: "Completed",
    paymentStatus: "Paid",
    paymentMethod: "Wallet",
    bookingType: "Member Group",
    timestamp: Date.now() - 86400000
  },
  {
    id: 104,
    poolId: 1,
    poolName: "Olympic Standard Pool",
    bookingDate: "2026-05-25",
    timeSlot: "10:00 AM",
    userEmail: "sneha.verma@example.com",
    userName: "Sneha Verma",
    userPhone: "+91 6543210987",
    isGroupBooking: false,
    groupSize: 1,
    totalPrice: 250.0,
    status: "Cancelled",
    paymentStatus: "Refunded",
    paymentMethod: "Wallet",
    bookingType: "Single",
    timestamp: Date.now() - 3600000 * 12
  }
];

export const initialProfiles: UserProfile[] = [
  {
    email: "rahulraj.kumar65@gmail.com",
    name: "Rahul Raj",
    phone: "+91 9876543210",
    membershipTier: "Standard Monthly",
    membershipExpiryDays: 24,
    walletBalance: 450.0,
    membershipSlot: "08:00 AM",
    role: "owner",
    permissions: ["view_pools", "book_pool", "view_history", "refund_approvals", "pool_management", "staff_assigned"],
    loginDevice: "Android Simulator",
    lastLogin: Date.now() - 60000,
    accountStatus: "Active"
  },
  {
    email: "shreya.singh@gmail.com",
    name: "Shreya Singh",
    phone: "+91 8765432109",
    membershipTier: "Guest",
    membershipExpiryDays: 0,
    walletBalance: 1200.0,
    membershipSlot: null,
    role: "swimmer",
    permissions: ["view_pools", "book_pool", "view_history"],
    loginDevice: "iPhone 15",
    lastLogin: Date.now() - 3600000 * 2,
    accountStatus: "Active"
  },
  {
    email: "amit.sharma@example.com",
    name: "Amit Sharma",
    phone: "+91 7654321098",
    membershipTier: "Children Monthly",
    membershipExpiryDays: 12,
    walletBalance: 80.0,
    membershipSlot: "03:00 PM",
    role: "swimmer",
    permissions: ["view_pools", "book_pool", "view_history"],
    loginDevice: "Android Device",
    lastLogin: Date.now() - 86400000,
    accountStatus: "Active"
  },
  {
    email: "vipin.guard@pool.com",
    name: "Vipin Malik",
    phone: "+91 7439128340",
    membershipTier: "Guest",
    membershipExpiryDays: 0,
    walletBalance: 15.0,
    membershipSlot: null,
    role: "manager",
    permissions: ["view_pools", "slot_handling", "attendance_monitoring"],
    loginDevice: "Samsung Web Browser",
    lastLogin: Date.now() - 3600000 * 4,
    accountStatus: "Active"
  },
  {
    email: "priya.staff@pool.com",
    name: "Priya Sen",
    phone: "+91 9123456789",
    membershipTier: "Guest",
    membershipExpiryDays: 0,
    walletBalance: 150.0,
    membershipSlot: null,
    role: "admin",
    permissions: ["booking_management", "user_support", "slot_handling", "attendance_monitoring"],
    loginDevice: "MacBook Pro",
    lastLogin: Date.now() - 3600000 * 1,
    accountStatus: "Active"
  }
];

export const initialNotifications: NotificationLog[] = [
  {
    id: 1,
    title: "System Hydration Seed Successful",
    message: "Initial databases correctly initialized. Seeding completed for Olympic Standard, Splash Royale, and Sky Horizon pools.",
    timestamp: Date.now() - 86400000 * 2,
    isRead: true
  },
  {
    id: 2,
    title: "New Booking Registered ✅",
    message: "User Rahul Raj scheduled are standard 08:00 AM slot. Payment processed via digital wallet.",
    timestamp: Date.now() - 3600000 * 2,
    isRead: false
  },
  {
    id: 3,
    title: "Support Refund Escalation Handled",
    message: "Booking refund dispatched back to user card wallet since slot was closed due to rain.",
    timestamp: Date.now() - 3600000 * 12,
    isRead: false
  }
];

import './globals.css';
import React from 'react';

export const metadata = {
  title: 'BAU Swimming Pool Web Admin Hub',
  description: 'Enterprise Responsive Web Management System for Swimming Pool Bookings, Memberships, & Analytics.',
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="en" className="dark h-full">
      <body className="h-full text-slate-100 selection:bg-teal-500/30 selection:text-teal-200">
        {children}
      </body>
    </html>
  );
}

// App.jsx
import { useState, useEffect } from 'react';
import { useAuthStore } from './store/data';
import LoginSignup from './components/LoginSignup';
import CustomerPortal from './components/CustomerPortal';
import AdminPortal from './components/AdminPortal';
import { ShieldCheck, UserCheck } from 'lucide-react';
import './App.css';

export default function App() {
   const { isAuthenticated,user, logout } = useAuthStore();
   console.log(isAuthenticated);
   console.log(user);
  return (
    <div className="app-shell">
      {/* Dynamic routing rendering based on session role */}
      {!isAuthenticated ? (
        <LoginSignup/>
      ) : isAuthenticated  && user?.role === 'ADMIN' ? (
        <AdminPortal/>
      ) : isAuthenticated  && user?.role === 'CUSTOMER' ? (
        <CustomerPortal/>
      ) : (
        // Safeguard if a session customer goes missing (e.g. wiped or wrong state)
        <div className="fallback-container">
          <div className="fallback-card">
            <ShieldCheck className="fallback-icon" />
            <h2 className="fallback-title">Active Core Mismatch</h2>
            <p className="fallback-text">
              The authenticated customer profile is no longer synchronized with the primary ledger.
            </p>
            <button
              onClick={logout}
              className="fallback-button"
            >
              Reset Session
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
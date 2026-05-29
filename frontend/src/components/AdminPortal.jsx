// AdminPortal.jsx

import React, { useEffect, useState } from 'react';
import { motion } from 'framer-motion';
import {
  Users,
  Search,
  UserPlus,
  Edit3,
  Trash2,
  ShieldAlert,
  DollarSign,
  X,
  CheckCircle2,
  AlertCircle,
  Activity,
  LogOut,
  Sliders,
  UserCheck,
} from 'lucide-react';

import './AdminPortal.css';
import { useAuthStore } from '../store/data';
import {
  adminGetCustomers,
  adminUpdateCustomer,
  adminSearchCustomer,
} from '../service/admin_service';

const AdminPortal = () => {

  const [customers, setCustomers] = useState([]);
   const { user, logout } = useAuthStore();

  const [activeTab, setActiveTab] = useState('all_customers');
  const [searchQuery, setSearchQuery] = useState('');

  const [editingCustomer, setEditingCustomer] = useState(null);

  const [editName, setEditName] = useState('');
  const [editEmail, setEditEmail] = useState('');
  const [editPhone, setEditPhone] = useState('');
  const [editAge, setEditAge] = useState(0);
  const [editGender, setEditGender] = useState('');
  const [editType, setEditType] = useState('SAVING');
  const [editBalance, setEditBalance] = useState('0');

  const [editSuccessMsg, setEditSuccessMsg] = useState('');
  const [editErrorMsg, setEditErrorMsg] = useState('');

  // =========================
  // LOAD CUSTOMERS
  // =========================
  useEffect(() => {
    fetchCustomers();
  }, []);

  const fetchCustomers = async () => {
    try {
      const response = await adminGetCustomers(user?.id);

      console.log(response);

      setCustomers(response || []);
    } catch (error) {
      console.log(error);
    }
  };

  // =========================
  // SEARCH CUSTOMER
  // =========================
  const handleSearch = async (value) => {
    setSearchQuery(value);

    if (!value.trim()) {
      fetchCustomers();
      return;
    }

    try {
      const response = await adminSearchCustomer(value);

      if (response) {
        setCustomers(Array.isArray(response) ? response : [response]);
      }
    } catch (error) {
      console.log(error);
    }
  };

  // =========================
  // FILTER
  // =========================
  const filteredCustomers = customers.filter((c) => {
    const q = searchQuery.toLowerCase();

    return (
      c.fullName?.toLowerCase().includes(q) ||
      c.email?.toLowerCase().includes(q) ||
      c.accno?.toString().includes(q) ||
      c.contact?.toString().includes(q)
    );
  });

  // =========================
  // STATS
  // =========================
  const totalCapital = customers.reduce(
    (sum, c) => sum + (c.balance || 0),
    0
  );

  const maxBalance =
    customers.length > 0
      ? Math.max(...customers.map((c) => c.balance || 0))
      : 0;

  // =========================
  // EDIT START
  // =========================
  const startEdit = (cust) => {
    setEditingCustomer(cust);

    setEditName(cust.fullName || '');
    setEditEmail(cust.email || '');
    setEditPhone(cust.contact || '');
    setEditAge(cust.age || 0);
    setEditGender(cust.gender || '');
    setEditType(cust.accountType || 'SAVING');
    setEditBalance(cust.balance || 0);

    setEditSuccessMsg('');
    setEditErrorMsg('');
  };

  // =========================
  // UPDATE CUSTOMER
  // =========================
  const handleEditSubmit = async (e) => {
    e.preventDefault();

    try {
      const updatedData = {
        fullName: editName,
        email: editEmail,
        contact: editPhone,
        age: editAge,
        gender: editGender,
        accountType: editType,
        balance: Number(editBalance),
      };

      await adminUpdateCustomer(editingCustomer.accno, updatedData);

      setCustomers((prev) =>
        prev.map((cust) =>
          cust.accno === editingCustomer.accno
            ? {
                ...cust,
                ...updatedData,
              }
            : cust
        )
      );

      setEditSuccessMsg('Customer updated successfully');

      setTimeout(() => {
        setEditingCustomer(null);
      }, 1500);

    } catch (error) {
      console.log(error);
      setEditErrorMsg('Failed to update customer');
    }
  };

  return (
    <div className="admin-container">

      {/* Sidebar */}
      <aside className="admin-sidebar">

        <div className="admin-sidebar-top">

          <div className="admin-sidebar-header">
            <div className="admin-logo">
              <div className="admin-logo-icon">
                <ShieldAlert className="icon-md" />
              </div>

              <div>
                <h2 className="admin-logo-title">
                  Treasury Console
                </h2>

                <span className="admin-logo-subtitle">
                  SUPER ADMIN MODE
                </span>
              </div>
            </div>
          </div>

          <nav className="admin-nav">

            <button
              onClick={() => setActiveTab('all_customers')}
              className={`admin-nav-item ${
                activeTab === 'all_customers'
                  ? 'admin-nav-item-active'
                  : ''
              }`}
            >
              <Users className="icon-sm" />
              <span>All Customers Ledger</span>
            </button>

            <button
              onClick={() => setActiveTab('search_customer')}
              className={`admin-nav-item ${
                activeTab === 'search_customer'
                  ? 'admin-nav-item-active'
                  : ''
              }`}
            >
              <Search className="icon-sm" />
              <span>Search Customer Desk</span>
            </button>

          </nav>
        </div>

        <div className="admin-sidebar-footer">

          <div className="admin-supervisor-badge">
            <div className="admin-supervisor-header">
              <UserCheck className="icon-sm" />
              <span>Active Supervisor</span>
            </div>

            <p className="admin-supervisor-id">
              ID: SECURE-SUPER-01
            </p>
          </div>

          <button onClick={logout} className="admin-logout-btn">
            <LogOut className="icon-sm" />
            <span>Terminate Admin Session</span>
          </button>

        </div>
      </aside>

      {/* Main */}
      <main className="admin-main">

        <header className="admin-header">

          <div>
            <span className="admin-header-badge">
              Enterprise Control Unit
            </span>

            <h1 className="admin-header-title">
              Global Client Custody Files
            </h1>
          </div>

          <div className="admin-header-status">
            <span>Server Level:</span>

            <span className="admin-header-status-highlight">
              Level-5 Super-Admin Authorization
            </span>
          </div>

        </header>

        {/* Stats */}
        <div className="admin-stats-grid">

          <div className="admin-stat-card">
            <div className="admin-stat-header">
              <span>Total Clients Registered</span>
              <Users className="icon-md text-emerald" />
            </div>

            <div className="admin-stat-value">
              {customers.length} Accounts
            </div>
          </div>

          <div className="admin-stat-card">
            <div className="admin-stat-header">
              <span>Total Balance</span>
              <DollarSign className="icon-md text-emerald" />
            </div>

            <div className="admin-stat-value text-emerald">
              ${totalCapital.toLocaleString()}
            </div>
          </div>

          <div className="admin-stat-card">
            <div className="admin-stat-header">
              <span>Highest Balance</span>
              <Activity className="icon-md text-emerald" />
            </div>

            <div className="admin-stat-value">
              ${maxBalance.toLocaleString()}
            </div>
          </div>

        </div>

        {/* Search */}
        <div className="admin-table-filter">
          <Search className="icon-xs" />

          <input
            type="text"
            placeholder="Search customer..."
            value={searchQuery}
            onChange={(e) => handleSearch(e.target.value)}
          />
        </div>

        {/* Table */}
        <div className="admin-table-wrapper">

          <table className="admin-table">

            <thead>
              <tr>
                <th>Account No</th>
                <th>Name</th>
                <th>Email</th>
                <th>Contact</th>
                <th>Age</th>
                <th>Gender</th>
                <th>Type</th>
                <th>Balance</th>
                <th>Actions</th>
              </tr>
            </thead>

            <tbody>

              {filteredCustomers.map((c) => (
                <tr key={c.accno}>

                  <td>{c.accno}</td>

                  <td>{c.fullName}</td>

                  <td>{c.email}</td>

                  <td>{c.contact}</td>

                  <td>{c.age}</td>

                  <td>{c.gender}</td>

                  <td>{c.accountType}</td>

                  <td>${c.balance}</td>

                  <td className="admin-table-actions">

                    <button
                      onClick={() => startEdit(c)}
                      className="admin-edit-btn"
                    >
                      <Edit3 className="icon-xs" />
                      <span>Edit</span>
                    </button>

                  </td>

                </tr>
              ))}

            </tbody>
          </table>
        </div>

        {/* Edit Modal */}
        {editingCustomer && (

          <div className="admin-modal-overlay">

            <motion.div
              initial={{ scale: 0.95, opacity: 0 }}
              animate={{ scale: 1, opacity: 1 }}
              className="admin-modal"
            >

              <button
                onClick={() => setEditingCustomer(null)}
                className="admin-modal-close"
              >
                <X className="icon-md" />
              </button>

              <div className="admin-modal-header">
                <h3>
                  <Sliders className="icon-md text-emerald" />
                  <span>
                    Configure client: {editingCustomer.fullName}
                  </span>
                </h3>
              </div>

              {editErrorMsg && (
                <div className="admin-alert-error">
                  <AlertCircle className="icon-sm" />
                  <span>{editErrorMsg}</span>
                </div>
              )}

              {editSuccessMsg && (
                <div className="admin-alert-success">
                  <CheckCircle2 className="icon-sm" />
                  <span>{editSuccessMsg}</span>
                </div>
              )}

              <form
                onSubmit={handleEditSubmit}
                className="admin-form"
              >

                <div className="admin-form-group">
                  <label>Name</label>

                  <input
                    type="text"
                    value={editName}
                    onChange={(e) => setEditName(e.target.value)}
                  />
                </div>

                <div className="admin-form-group">
                  <label>Email</label>

                  <input
                    type="email"
                    value={editEmail}
                    onChange={(e) => setEditEmail(e.target.value)}
                  />
                </div>

                <div className="admin-form-group">
                  <label>Contact</label>

                  <input
                    type="text"
                    value={editPhone}
                    onChange={(e) => setEditPhone(e.target.value)}
                  />
                </div>

                <div className="admin-form-group">
                  <label>Age</label>

                  <input
                    type="number"
                    value={editAge}
                    onChange={(e) => setEditAge(e.target.value)}
                  />
                </div>

                <div className="admin-form-group">
                  <label>Gender</label>

                  <select
                    value={editGender}
                    onChange={(e) => setEditGender(e.target.value)}
                  >
                    <option>Male</option>
                    <option>Female</option>
                    <option>Other</option>
                  </select>
                </div>

                <div className="admin-form-group">
                  <label>Account Type</label>

                  <select
                    value={editType}
                    onChange={(e) => setEditType(e.target.value)}
                  >
                    <option value="SAVING">SAVING</option>
                    <option value="CURRENT">CURRENT</option>
                  </select>
                </div>

                <div className="admin-form-group">
                  <label>Balance</label>

                  <input
                    type="number"
                    value={editBalance}
                    onChange={(e) => setEditBalance(e.target.value)}
                  />
                </div>

                <div className="admin-modal-actions">

                  <button
                    type="button"
                    onClick={() => setEditingCustomer(null)}
                    className="admin-cancel-btn"
                  >
                    Cancel
                  </button>

                  <button
                    type="submit"
                    className="admin-submit-btn"
                  >
                    Update
                  </button>

                </div>

              </form>

            </motion.div>
          </div>
        )}
      </main>
    </div>
  );
};

export default AdminPortal;
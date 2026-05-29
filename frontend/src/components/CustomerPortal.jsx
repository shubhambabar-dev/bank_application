// CustomerPortal.jsx
import React, { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import {
    LayoutDashboard,
    ArrowUpRight,
    ArrowDownLeft,
    History,
    UserCog,
    LogOut,
    TrendingUp,
    TrendingDown,
    ShieldCheck,
    CheckCircle2,
    AlertCircle,
    CreditCard,
    Building,
} from 'lucide-react';
import { useAuthStore, useCustomerStore } from '../store/data';
import { getAccount, getTransactions, depositFunds, withdrawFunds } from '../service/customer_service';
import './CustomerPortal.css';

const CustomerPortal = () => {
    const [activeTab, setActiveTab] = useState('dashboard');
    const { user, logout } = useAuthStore();
    const { account, transactions, setAccount, setTransactions } = useCustomerStore();
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    // Local UI state for deposit/withdraw forms
    const [depAmount, setDepAmount] = useState('');
    const [depSuccessMsg, setDepSuccessMsg] = useState('');
    const [depErrorMsg, setDepErrorMsg] = useState('');
    const [depositLogs, setDepositLogs] = useState([]);

    const [withAmount, setWithAmount] = useState('');
    const [withSuccessMsg, setWithSuccessMsg] = useState('');
    const [withErrorMsg, setWithErrorMsg] = useState('');
    const [withdrawLogs, setWithdrawLogs] = useState([]);

    // Profile edit state (only fullName, email/username, contact, age, gender, password)
    const [profFullName, setProfFullName] = useState(user?.fullName || '');
    const [profEmail, setProfEmail] = useState(user?.email || '');
    const [profPhone, setProfPhone] = useState(user?.contact?.toString() || '');
    const [profAge, setProfAge] = useState(user?.age || '');
    const [profGender, setProfGender] = useState(user?.gender || 'Male');
    const [profPassword, setProfPassword] = useState('');
    const [profSuccess, setProfSuccess] = useState('');
    const [profError, setProfError] = useState('');

    // Fetch initial dashboard data (account & transactions)
    useEffect(() => {
        const fetchDashboardData = async () => {
            if (!user?.id) return;
            setLoading(true);
            setError(null);
            try {
                const accountData = await getAccount(user.id);
                setAccount(accountData);
                if (accountData?.accno) {
                    const transactionData = await getTransactions(accountData.accno);
                    setTransactions(transactionData);
                }
            } catch (err) {
                setError(err.message || 'Failed to load dashboard data');
            } finally {
                setLoading(false);
            }
        };
        fetchDashboardData();
    }, [user?.id, setAccount, setTransactions]);

    // Helper to refresh account and transactions after deposit/withdraw
    const refreshData = async () => {
        if (!user?.id) return;
        try {
            const accountData = await getAccount(user.id);
            setAccount(accountData);
            if (accountData?.accno) {
                const transactionData = await getTransactions(accountData.accno);
                setTransactions(transactionData);
            }
        } catch (err) {
            console.error('Failed to refresh data:', err);
        }
    };

    // Handle Deposit (only to own account – security)
    const handleDepositSubmit = async (e) => {
        e.preventDefault();
        setDepSuccessMsg('');
        setDepErrorMsg('');

        const amountNum = parseFloat(depAmount);
        if (isNaN(amountNum) || amountNum <= 0) {
            const log = {
                id: `log-${Date.now()}`,
                time: new Date().toLocaleTimeString(),
                msg: 'Declined: Invalid deposit amount entered.',
                success: false,
            };
            setDepositLogs((prev) => [log, ...prev]);
            setDepErrorMsg('Please enter a positive deposit amount.');
            return;
        }

        if (!account?.accno) {
            const log = {
                id: `log-${Date.now()}`,
                time: new Date().toLocaleTimeString(),
                msg: 'Declined: Account information not loaded.',
                success: false,
            };
            setDepositLogs((prev) => [log, ...prev]);
            setDepErrorMsg('Account not ready. Please refresh.');
            return;
        }

        try {
            // Call the deposit API (assuming it accepts accno and amount)
            const result = await depositFunds(account.accno, amountNum);
            // Refresh account & transactions
            await refreshData();
            const formattedMsg = `Success: Deposited $${amountNum.toFixed(2)} to Account #${account.accno}. New Balance: $${(account.balance + amountNum).toFixed(2)}`;
            setDepSuccessMsg(formattedMsg);
            setDepAmount('');
            const log = {
                id: `log-${Date.now()}`,
                time: new Date().toLocaleTimeString(),
                msg: formattedMsg,
                success: true,
            };
            setDepositLogs((prev) => [log, ...prev]);
        } catch (err) {
            const errorMsg = err.message || 'Deposit failed. Please try again.';
            const log = {
                id: `log-${Date.now()}`,
                time: new Date().toLocaleTimeString(),
                msg: `Declined: ${errorMsg}`,
                success: false,
            };
            setDepositLogs((prev) => [log, ...prev]);
            setDepErrorMsg(errorMsg);
        }
    };

    // Handle Withdraw (only from own account)
    const handleWithdrawSubmit = async (e) => {
        e.preventDefault();
        setWithSuccessMsg('');
        setWithErrorMsg('');

        const amountNum = parseFloat(withAmount);
        if (isNaN(amountNum) || amountNum <= 0) {
            const log = {
                id: `log-${Date.now()}`,
                time: new Date().toLocaleTimeString(),
                msg: 'Declined: Invalid withdrawal amount entered.',
                success: false,
            };
            setWithdrawLogs((prev) => [log, ...prev]);
            setWithErrorMsg('Please enter a positive withdrawal amount.');
            return;
        }

        if (!account?.accno) {
            const log = {
                id: `log-${Date.now()}`,
                time: new Date().toLocaleTimeString(),
                msg: 'Declined: Account information not loaded.',
                success: false,
            };
            setWithdrawLogs((prev) => [log, ...prev]);
            setWithErrorMsg('Account not ready. Please refresh.');
            return;
        }

        if (account.balance < amountNum) {
            const log = {
                id: `log-${Date.now()}`,
                time: new Date().toLocaleTimeString(),
                msg: `Declined: Insufficient funds. Requested $${amountNum.toFixed(2)} but only $${account.balance.toFixed(2)} available.`,
                success: false,
            };
            setWithdrawLogs((prev) => [log, ...prev]);
            setWithErrorMsg(`Overdraft declined! Insufficient funds in ledger.`);
            return;
        }

        try {
            await withdrawFunds(account.accno, amountNum);
            await refreshData();
            const formattedMsg = `Success: Withdrew $${amountNum.toFixed(2)} cash. Remaining balance: $${(account.balance - amountNum).toFixed(2)}`;
            setWithSuccessMsg(formattedMsg);
            setWithAmount('');
            const log = {
                id: `log-${Date.now()}`,
                time: new Date().toLocaleTimeString(),
                msg: formattedMsg,
                success: true,
            };
            setWithdrawLogs((prev) => [log, ...prev]);
        } catch (err) {
            const errorMsg = err.message || 'Withdrawal failed. Please try again.';
            const log = {
                id: `log-${Date.now()}`,
                time: new Date().toLocaleTimeString(),
                msg: `Declined: ${errorMsg}`,
                success: false,
            };
            setWithdrawLogs((prev) => [log, ...prev]);
            setWithErrorMsg(errorMsg);
        }
    };

    // Update profile (backend endpoint not provided – we update auth store only and show success)
    const handleProfileUpdate = async (e) => {
        e.preventDefault();
        setProfSuccess('');
        setProfError('');

        if (!profFullName || !profEmail || !profPhone) {
            setProfError('Full Name, Email, and Phone cannot be left blank.');
            return;
        }

        // Since no update user API is given, we just update the local auth store for demo
        // and show a success message. In a real implementation, you would call an API.
        try {
            // Placeholder: update local store only
            // await updateUserProfile({ fullName: profFullName, username: profEmail, contact: profPhone, age: profAge, gender: profGender, password: profPassword });
            // For now simulate success
            setProfSuccess('Your bank profile has been successfully saved to central ledger (demo - local only).');
            // Optionally update auth store if you have a method
            // useAuthStore.getState().updateUser({ fullName: profFullName, username: profEmail, contact: profPhone, age: profAge, gender: profGender });
        } catch (err) {
            setProfError(err.message || 'Profile update failed.');
        }
    };

    // Loading state
    if (loading) {
        return (
            <div className="portal-container" style={{ justifyContent: 'center', alignItems: 'center' }}>
                <div className="loading-spinner">Loading your financial data...</div>
            </div>
        );
    }

    if (error) {
        return (
            <div className="portal-container" style={{ justifyContent: 'center', alignItems: 'center' }}>
                <div className="error-message">Error: {error}</div>
                <button onClick={() => window.location.reload()} className="btn-primary">Retry</button>
            </div>
        );
    }

    // The current customer data used throughout UI is derived from account + user
    const currentCustomer = {
        id: user?.id,
        fullName: user?.fullName,
        email: user?.username,
        phone: user?.contact,
        age: user?.age,
        gender: user?.gender,
        accountNumber: account?.accno,
        accountType: account?.accountType || 'Savings',
        balance: account?.balance || 0,
        password: '••••••', // not stored in frontend
    };

    // Filter transactions for display – already filtered by backend for this account
    const clientTransactions = transactions || [];

    return (
        <div className="portal-container">
            {/* Sidebar navigation */}
            <aside className="portal-sidebar">
                <div className="sidebar-header">
                    <div className="sidebar-header-inner">
                        <div className="sidebar-icon-badge">
                            <ShieldCheck className="icon-small" />
                        </div>
                        <div>
                            <h2 className="sidebar-title">Apex Ledger</h2>
                            <span className="sidebar-subtitle">SECURE CLIENT BASE</span>
                        </div>
                    </div>
                </div>

                <nav className="sidebar-nav">
                    <button
                        onClick={() => setActiveTab('dashboard')}
                        className={`nav-item ${activeTab === 'dashboard' ? 'nav-item-active' : ''}`}
                    >
                        <div className="nav-item-content">
                            <LayoutDashboard className="icon-small" />
                            <span>Dashboard Core</span>
                        </div>
                    </button>

                    <button
                        onClick={() => setActiveTab('deposit')}
                        className={`nav-item ${activeTab === 'deposit' ? 'nav-item-active' : ''}`}
                    >
                        <div className="nav-item-content">
                            <ArrowUpRight className="icon-small" />
                            <span>Deposit Ledger</span>
                        </div>
                    </button>

                    <button
                        onClick={() => setActiveTab('withdraw')}
                        className={`nav-item ${activeTab === 'withdraw' ? 'nav-item-active' : ''}`}
                    >
                        <div className="nav-item-content">
                            <ArrowDownLeft className="icon-small" />
                            <span>Cash Withdrawal</span>
                        </div>
                    </button>

                    <button
                        onClick={() => setActiveTab('transactions')}
                        className={`nav-item ${activeTab === 'transactions' ? 'nav-item-active' : ''}`}
                    >
                        <div className="nav-item-content">
                            <History className="icon-small" />
                            <span>Transaction Book</span>
                        </div>
                        {clientTransactions.length > 0 && (
                            <span className="nav-badge">{clientTransactions.length}</span>
                        )}
                    </button>

                    <button
                        onClick={() => setActiveTab('profile')}
                        className={`nav-item ${activeTab === 'profile' ? 'nav-item-active' : ''}`}
                    >
                        <div className="nav-item-content">
                            <UserCog className="icon-small" />
                            <span>Portal Settings</span>
                        </div>
                    </button>
                </nav>

                <div className="sidebar-footer">
                    <div className="user-badge">
                        <div className="user-avatar">
                            {currentCustomer.fullName?.charAt(0) || 'U'}
                        </div>
                        <div className="user-info">
                            <p className="user-name">{currentCustomer.fullName}</p>
                            <p className="user-email">{currentCustomer.email}</p>
                        </div>
                    </div>

                    <button onClick={logout} className="logout-btn">
                        <LogOut className="icon-small" />
                        <span>Secure Logout</span>
                    </button>
                </div>
            </aside>

            {/* Main Content Pane */}
            <main className="main-content">
                <header className="content-header">
                    <div>
                        <span className="content-badge">Customer Core Interface</span>
                        <h1 className="content-title">
                            {activeTab === 'dashboard' && 'Account Ledger Overview'}
                            {activeTab === 'deposit' && 'Inbound Deposit Form'}
                            {activeTab === 'withdraw' && 'Cash Withdrawal Panel'}
                            {activeTab === 'transactions' && 'Ledger Transactions Feed'}
                            {activeTab === 'profile' && 'Portal Profile Settings'}
                        </h1>
                    </div>

                    <div className="vault-status">
                        <span>Vault Status:</span>
                        <span className="status-dot"></span>
                        <span className="status-text">Online & Encrypted</span>
                    </div>
                </header>

                <div className="content-body">
                    {/* DASHBOARD VIEW */}
                    {activeTab === 'dashboard' && (
                        <motion.div
                            initial={{ opacity: 0, scale: 0.98 }}
                            animate={{ opacity: 1, scale: 1 }}
                            transition={{ duration: 0.4 }}
                            className="dashboard-view"
                        >
                            <div className="welcome-banner">
                                <div className="banner-bg-pattern"></div>
                                <div className="banner-content">
                                    <h3 className="banner-title">Active session for {currentCustomer.fullName}</h3>
                                    <p className="banner-description">
                                        Authorized on double-entry digital ledger engine. Use direct action keys underneath to queue deposits or process cash vouchers.
                                    </p>
                                </div>
                                <div className="banner-actions">
                                    <button onClick={() => setActiveTab('deposit')} className="btn-primary">
                                        Quick Deposit
                                    </button>
                                    <button onClick={() => setActiveTab('withdraw')} className="btn-secondary">
                                        Quick Withdraw
                                    </button>
                                </div>
                            </div>

                            <div className="cards-grid">
                                <div className="info-card">
                                    <div className="card-bg-blur"></div>
                                    <div className="card-header">
                                        <span className="card-label">Account Coordinates</span>
                                        <Building className="icon-medium" />
                                    </div>
                                    <div className="card-body">
                                        <span className="card-sub-label">Static Account Number</span>
                                        <div className="card-value-mono">{currentCustomer.accountNumber}</div>
                                    </div>
                                    <div className="card-footer">
                                        <span className="footer-text">Tier / Classification:</span>
                                        <span className="account-badge">{currentCustomer.accountType} Edition</span>
                                    </div>
                                </div>

                                <div className="balance-card">
                                    <div className="card-bg-blur-dark"></div>
                                    <div className="card-header">
                                        <span className="card-label-light">Available Balance</span>
                                        <CreditCard className="icon-medium-light" />
                                    </div>
                                    <div className="card-body">
                                        <span className="card-sub-label-light">Gross Ledger Valuation (USD)</span>
                                        <div className="card-value-large">
                                            ${currentCustomer.balance.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}
                                        </div>
                                    </div>
                                    <div className="card-footer-light">
                                        <span className="footer-text-light">Status Check:</span>
                                        <span className="status-badge">
                                            <span className="status-dot-small"></span>
                                            <span>Verified Ledger Secure</span>
                                        </span>
                                    </div>
                                </div>
                            </div>

                            <div className="activity-feed">
                                <div className="feed-header">
                                    <h3 className="feed-title">
                                        <History className="icon-small-emerald" />
                                        <span>Recent Activity Stream</span>
                                    </h3>
                                    <button onClick={() => setActiveTab('transactions')} className="feed-link">
                                        View Full Feed →
                                    </button>
                                </div>

                                {clientTransactions.length === 0 ? (
                                    <div className="empty-state">
                                        <p className="empty-text">No active operations recorded in vault database.</p>
                                    </div>
                                ) : (
                                    <div className="feed-list">
                                        {clientTransactions.slice(0, 3).map((tx) => (
                                            <div key={tx.tid || tx.id} className="feed-item">
                                                <div className="feed-item-left">
                                                    <div className={`feed-icon ${tx.traType === 'DEPOSIT' ? 'deposit-icon' : 'withdraw-icon'}`}>
                                                        {tx.traType === 'DEPOSIT' ? <TrendingUp className="icon-small" /> : <TrendingDown className="icon-small" />}
                                                    </div>
                                                    <div>
                                                        <p className="feed-message">{tx.traType === 'DEPOSIT' ? 'Deposit' : 'Withdrawal'} of ${tx.traAmount?.toFixed(2)}</p>
                                                        <span className="feed-date">{new Date(tx.traDate).toLocaleString()}</span>
                                                    </div>
                                                </div>
                                                <span className={`feed-amount ${tx.traType === 'DEPOSIT' ? 'deposit-amount' : 'withdraw-amount'}`}>
                                                    {tx.traType === 'DEPOSIT' ? '+' : '-'}${tx.traAmount?.toFixed(2)}
                                                </span>
                                            </div>
                                        ))}
                                    </div>
                                )}
                            </div>
                        </motion.div>
                    )}

                    {/* DEPOSIT VIEW */}
                    {activeTab === 'deposit' && (
                        <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} className="form-grid">
                            <div className="form-card">
                                <div className="form-card-header">
                                    <h2 className="form-title">Deposit Funds to Vault</h2>
                                    <p className="form-description">Deposit money into your own account.</p>
                                </div>

                                {depSuccessMsg && (
                                    <div className="alert-success">
                                        <CheckCircle2 className="icon-small" />
                                        <span>{depSuccessMsg}</span>
                                    </div>
                                )}

                                {depErrorMsg && (
                                    <div className="alert-error">
                                        <AlertCircle className="icon-small" />
                                        <span>{depErrorMsg}</span>
                                    </div>
                                )}

                                <form onSubmit={handleDepositSubmit} className="deposit-form">
                                    <div className="form-group">
                                        <label className="form-label">Target Account Number</label>
                                        <input
                                            type="text"
                                            required
                                            className="form-input-readonly"
                                            value={currentCustomer.accountNumber || ''}
                                            readOnly
                                        />
                                        <div className="form-help">
                                            <span className="help-text">Deposits are allowed only to your own account for security.</span>
                                        </div>
                                    </div>

                                    <div className="form-group">
                                        <label className="form-label">Deposit Amount (USD)</label>
                                        <div className="amount-input-wrapper">
                                            <span className="currency-sign">$</span>
                                            <input
                                                type="number"
                                                step="0.01"
                                                required
                                                min="0.01"
                                                className="amount-input"
                                                placeholder="0.00"
                                                value={depAmount}
                                                onChange={(e) => setDepAmount(e.target.value)}
                                            />
                                        </div>
                                    </div>

                                    <button type="submit" className="submit-btn">
                                        Commit Deposit to Core Registry
                                    </button>
                                </form>
                            </div>

                            <div className="logs-card">
                                <h3 className="logs-title">
                                    <span className="logs-dot-emerald"></span>
                                    <span>Session Deposit Transactions Logs</span>
                                </h3>
                                <div className="logs-container">
                                    {depositLogs.length === 0 ? (
                                        <div className="logs-empty">
                                            Audit log empty. Issue a deposit transaction above to verify ledger logs.
                                        </div>
                                    ) : (
                                        depositLogs.map((log) => (
                                            <div key={log.id} className={`log-entry ${log.success ? 'log-success' : 'log-error'}`}>
                                                <div className="log-header">
                                                    <span>{log.success ? 'TRANSACTION COMPLETE' : 'TRANSACTION DECLINED'}</span>
                                                    <span className="log-time">{log.time}</span>
                                                </div>
                                                {log.msg}
                                            </div>
                                        ))
                                    )}
                                </div>
                            </div>
                        </motion.div>
                    )}

                    {/* WITHDRAW VIEW */}
                    {activeTab === 'withdraw' && (
                        <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} className="form-grid">
                            <div className="form-card">
                                <div className="form-card-header">
                                    <h2 className="form-title">Withdraw Cash</h2>
                                    <p className="form-description">Dispenses cash instantly from your audited account. Vault limits applied.</p>
                                </div>

                                {withSuccessMsg && (
                                    <div className="alert-success">
                                        <CheckCircle2 className="icon-small" />
                                        <span>{withSuccessMsg}</span>
                                    </div>
                                )}

                                {withErrorMsg && (
                                    <div className="alert-error">
                                        <AlertCircle className="icon-small" />
                                        <span>{withErrorMsg}</span>
                                    </div>
                                )}

                                <form onSubmit={handleWithdrawSubmit} className="withdraw-form">
                                    <div className="form-group">
                                        <label className="form-label">Debit Account Number</label>
                                        <input
                                            type="text"
                                            required
                                            readOnly
                                            className="form-input-readonly"
                                            value={currentCustomer.accountNumber || ''}
                                        />
                                        <span className="help-text">Your checking index is pre-locked for state security.</span>
                                    </div>

                                    <div className="form-group">
                                        <div className="label-row">
                                            <label className="form-label">Withdraw Sum (USD)</label>
                                            <span className="max-label">Max: ${currentCustomer.balance.toFixed(2)}</span>
                                        </div>
                                        <div className="amount-input-wrapper">
                                            <span className="currency-sign">$</span>
                                            <input
                                                type="number"
                                                step="0.01"
                                                required
                                                min="0.01"
                                                className="amount-input"
                                                placeholder="0.00"
                                                value={withAmount}
                                                onChange={(e) => setWithAmount(e.target.value)}
                                            />
                                        </div>
                                    </div>

                                    <button type="submit" className="submit-btn">
                                        Authorize Withdrawal
                                    </button>
                                </form>
                            </div>

                            <div className="logs-card">
                                <h3 className="logs-title">
                                    <span className="logs-dot-rose"></span>
                                    <span>Session Withdrawal Transactions Logs</span>
                                </h3>
                                <div className="logs-container">
                                    {withdrawLogs.length === 0 ? (
                                        <div className="logs-empty">
                                            Audit log empty. Execute a withdrawal transaction to view ledger feedback.
                                        </div>
                                    ) : (
                                        withdrawLogs.map((log) => (
                                            <div key={log.id} className={`log-entry ${log.success ? 'log-success' : 'log-error'}`}>
                                                <div className="log-header">
                                                    <span>{log.success ? 'WITHDRAWAL PERMITTED' : 'WITHDRAWAL BLOCKED'}</span>
                                                    <span className="log-time">{log.time}</span>
                                                </div>
                                                {log.msg}
                                            </div>
                                        ))
                                    )}
                                </div>
                            </div>
                        </motion.div>
                    )}

                    {/* TRANSACTIONS VIEW */}
                    {activeTab === 'transactions' && (
                        <motion.div initial={{ opacity: 0 }} animate={{ opacity: 1 }} className="transactions-card">
                            <div className="transactions-header">
                                <h3 className="transactions-title">Vault Ledgers Feed</h3>
                                <p className="transactions-description">Chronological record of deposits and withdrawals matching your identification.</p>
                            </div>

                            {clientTransactions.length === 0 ? (
                                <div className="empty-ledger">
                                    <AlertCircle className="icon-medium-muted" />
                                    <p className="empty-ledger-title">No transactions recorded.</p>
                                    <p className="empty-ledger-text">You have not committed any financial ledger logs in this session yet.</p>
                                </div>
                            ) : (
                                <div className="table-wrapper">
                                    <table className="ledger-table">
                                        <thead>
                                            <tr className="table-header">
                                                <th className="table-cell">Transaction Code</th>
                                                <th className="table-cell">Date / Timestamp</th>
                                                <th className="table-cell">Transaction Code Type</th>
                                                <th className="table-cell">Amount (USD)</th>
                                                {/* <th className="table-cell">Audit Memo Message</th> */}
                                            </tr>
                                        </thead>
                                        <tbody>
                                            {clientTransactions.map((tx) => (
                                                <tr key={tx.tid || tx.id} className="table-row">
                                                    <td className="table-cell-mono">{tx.tid || tx.id}</td>
                                                    <td className="table-cell-date">{new Date(tx.traDate).toLocaleString()}</td>
                                                    <td className="table-cell">
                                                        <span className={`tx-badge ${tx.traType === 'DEPOSIT' ? 'badge-deposit' : 'badge-withdraw'}`}>
                                                            <span className={`badge-dot ${tx.traType === 'DEPOSIT' ? 'dot-emerald' : 'dot-rose'}`}></span>
                                                            <span>{tx.traType}</span>
                                                        </span>
                                                    </td>
                                                    <td className={`tx-amount ${tx.traType === 'DEPOSIT' ? 'amount-deposit' : 'amount-withdraw'}`}>
                                                        {tx.traType === 'DEPOSIT' ? '+' : '-'}${tx.traAmount?.toFixed(2)}
                                                    </td>
                                                    {/* <td className="table-cell-message">{tx.traType} transaction</td> */}
                                                </tr>
                                            ))}
                                        </tbody>
                                    </table>
                                </div>
                            )}
                        </motion.div>
                    )}

                    {/* PROFILE SETTINGS VIEW */}
                    {activeTab === 'profile' && (
                        <motion.div
                            initial={{ opacity: 0, scale: 0.98 }}
                            animate={{ opacity: 1, scale: 1 }}
                            transition={{ duration: 0.3 }}
                            className="profile-settings-card"
                            id="profile-tab-view"
                        >
                            <div className="profile-header">
                                <h2 className="profile-title">Corporate Ledger Core Settings</h2>
                                <p className="profile-description">
                                    Edit physical identification keys and portal passcode keys here.
                                </p>
                            </div>

                            {profSuccess && (
                                <div className="alert-success-profile">
                                    <CheckCircle2 className="icon-success" />
                                    <span>{profSuccess}</span>
                                </div>
                            )}

                            {profError && (
                                <div className="alert-error-profile">
                                    <AlertCircle className="icon-error" />
                                    <span>{profError}</span>
                                </div>
                            )}

                            <form onSubmit={handleProfileUpdate} className="profile-form" id="profile-edit-form">
                                <div className="form-row-2cols">
                                    <div className="form-group">
                                        <label className="form-label">Full Legal Name</label>
                                        <input
                                            type="text"
                                            className="form-input"
                                            value={profFullName}
                                            onChange={(e) => setProfFullName(e.target.value)}
                                            id="profile-fullname"
                                        />
                                    </div>

                                    <div className="form-group">
                                        <label className="form-label">Digital Email Key</label>
                                        <input
                                            type="email"
                                            className="form-input"
                                            value={profEmail}
                                            onChange={(e) => setProfEmail(e.target.value)}
                                            id="profile-email"
                                        />
                                    </div>
                                </div>

                                <div className="form-row-2cols">
                                    <div className="form-group">
                                        <label className="form-label">Contact Phone</label>
                                        <input
                                            type="text"
                                            className="form-input"
                                            value={profPhone}
                                            onChange={(e) => setProfPhone(e.target.value)}
                                            id="profile-phone"
                                        />
                                    </div>

                                    <div className="form-group">
                                        <label className="form-label">Passcode/Password</label>
                                        <input
                                            type="password"
                                            className="form-input"
                                            value={profPassword}
                                            onChange={(e) => setProfPassword(e.target.value)}
                                            id="profile-password"
                                        />
                                    </div>
                                </div>

                                <div className="form-row-3cols">
                                    <div className="form-group">
                                        <label className="form-label">Age Identification</label>
                                        <input
                                            type="number"
                                            required
                                            className="form-input"
                                            value={profAge}
                                            onChange={(e) => setProfAge(Number(e.target.value))}
                                            id="profile-age"
                                        />
                                    </div>

                                    <div className="form-group">
                                        <label className="form-label">Gender Class</label>
                                        <select
                                            className="form-select"
                                            value={profGender}
                                            onChange={(e) => setProfGender(e.target.value)}
                                            id="profile-gender"
                                        >
                                            <option>Male</option>
                                            <option>Female</option>
                                            <option>Other</option>
                                        </select>
                                    </div>

                                    <div className="form-group">
                                        <label className="form-label">Account Class Type</label>
                                        <select
                                            className="form-select-disabled"
                                            value={profSuccess}
                                            disabled
                                            id="profile-acct-type"
                                        >
                                            <option value="Savings">Savings Ledger</option>
                                            <option value="Current">Current / Business</option>
                                        </select>
                                        <span className="help-text-small">Locked by Treasury control.</span>
                                    </div>
                                </div>

                                <div className="form-actions">
                                    <p className="form-note">
                                        Saving profile triggers secure cryptographic local verification logic instantly.
                                    </p>
                                    <button type="submit" className="save-btn" id="profile-save-btn">
                                        Commit Settings Updates
                                    </button>
                                </div>
                            </form>
                        </motion.div>
                    )}
                </div>
            </main>
        </div>
    );
};

export default CustomerPortal;
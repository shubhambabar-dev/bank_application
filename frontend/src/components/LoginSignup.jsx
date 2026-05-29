import React, { useState } from 'react';
import { apiRequest } from '../api';
import { useAuthStore } from '../store/data';
import './LoginSignup.css';

export default function LoginSignup() {
    const [mode, setMode] = useState('login');
    const login = useAuthStore((state) => state.login);

    // Login form states
    const [loginUsername, setLoginUsername] = useState('');
    const [loginPassword, setLoginPassword] = useState('');
    const [loginError, setLoginError] = useState('');
    const [loginLoading, setLoginLoading] = useState(false);

    // Signup form states
    const [fullName, setFullName] = useState('');
    const [email, setEmail] = useState('');
    const [phone, setPhone] = useState('');
    const [password, setPassword] = useState('');
    const [age, setAge] = useState('');
    const [gender, setGender] = useState('Male');
    const [accountType, setAccountType] = useState('Savings');
    const [signupError, setSignupError] = useState('');
    const [signupSuccess, setSignupSuccess] = useState('');
    const [signupLoading, setSignupLoading] = useState(false);

    const handleLoginSubmit = async (e) => {
        e.preventDefault();
        setLoginError('');
        setLoginLoading(true);

        if (!loginUsername || !loginPassword) {
            setLoginError('Please enter both username and password.');
            setLoginLoading(false);
            return;
        }

        try {
            // Single login endpoint for both customer and admin
            const response = await apiRequest('/login', 'POST', {
                email: loginUsername,
                password: loginPassword,
            });

            login(response);
            console.log(response);
        } catch (err) {
            setLoginError(err.message || 'Login failed. Please check your credentials.');
        } finally {
            setLoginLoading(false);
        }
    };

    const handleSignupSubmit = async (e) => {
        e.preventDefault();
        setSignupError('');
        setSignupSuccess('');
        setSignupLoading(true);

        // Validation
        if (!fullName || !email || !phone || !password || !age) {
            setSignupError('All fields are required.');
            setSignupLoading(false);
            return;
        }

        if (Number(age) < 18) {
            setSignupError('Customers must be at least 18 years old.');
            setSignupLoading(false);
            return;
        }

        if (password.length < 6) {
            setSignupError('Password must be at least 6 characters long for security.');
            setSignupLoading(false);
            return;
        }

        // Generate a username from full name
        const proposedUsername = fullName.toLowerCase().replace(/\s+/g, '').substring(0, 10);

        // Prepare payload matching backend User entity + extra fields
        const userData = {
            fullName,
            username: proposedUsername,
            email,
            contact: phone,   // assuming backend uses "contact" for phone
            age: Number(age),
            gender,
            password,
            accountType,      // may be used by service to create correct account type
            role: 'CUSTOMER',
        };

        try {
            const newCustomer = await apiRequest('/customer/register', 'POST', userData);
            // On successful registration, show account details
            const accountNumber = newCustomer.accountNumber || newCustomer.accno || 'generated';
            setSignupSuccess(
                `Account created! Your Account Number is ${accountNumber}. ` +
                `Default starter credit of $500 applied. Your username to log in is "${proposedUsername}".`
            );
            // Reset form
            setFullName('');
            setEmail('');
            setPhone('');
            setPassword('');
            setAge('');
            // Optionally switch to login after a few seconds or with a button
        } catch (err) {
            setSignupError(err.message || 'Registration failed. Please try again.');
        } finally {
            setSignupLoading(false);
        }
    };

    return (
        <div className="auth-container">
            <div className="auth-sidebar">
                <div className="sidebar-bg-pattern"></div>
                <div className="brand-header">
                    <div className="brand-logo-icon">✓</div>
                    <div>
                        <h1 className="brand-title">APEX BANK</h1>
                        <p className="brand-subtitle">SECURE FINANCE</p>
                    </div>
                </div>

                <div className="brand-pitch">
                    <span className="version-tag">
                        <span>Digital Ledger Engine v2.4</span>
                    </span>
                    <h2 className="pitch-heading">Seamless banking in a complex world.</h2>
                    <p className="pitch-text">
                        Keep track of personal deposits, real-time balances, and transactions with double-entry security assurance.
                    </p>
                </div>

                <div className="brand-footer">
                    <div className="deposit-assurance">
                        <span className="assurance-label">Total safe deposits: </span>
                        <span className="assurance-value">100% Client-Side Assured</span>
                    </div>
                </div>
            </div>

            <div className="auth-form-section">
                <div className="form-wrapper">
                    {mode === 'login' && (
                        <div className="auth-card">
                            <div className="card-header">
                                <h2>Welcome back</h2>
                            </div>

                            {loginError && <div className="alert alert-error">{loginError}</div>}

                            <form onSubmit={handleLoginSubmit} className="form-group-container">
                                <div className="input-block">
                                    <label>Username or Email</label>
                                    <div className="input-wrapper">
                                        <input
                                            type="text"
                                            placeholder="e.g. shubham, admin"
                                            value={loginUsername}
                                            onChange={(e) => setLoginUsername(e.target.value)}
                                        />
                                    </div>
                                </div>

                                <div className="input-block">
                                    <label>Password</label>
                                    <div className="input-wrapper">
                                        <input
                                            type="password"
                                            placeholder="••••••••"
                                            value={loginPassword}
                                            onChange={(e) => setLoginPassword(e.target.value)}
                                        />
                                    </div>
                                </div>

                                <button type="submit" className="submit-btn" disabled={loginLoading}>
                                    {loginLoading ? 'Logging in...' : 'Log In Securely'}
                                </button>
                            </form>

                            <div className="card-footer">
                                <span>New to Apex Bank?</span>
                                <button
                                    onClick={() => {
                                        setMode('signup');
                                        setSignupError('');
                                        setSignupSuccess('');
                                    }}
                                    className="link-btn font-semibold"
                                >
                                    Create client account →
                                </button>
                            </div>
                        </div>
                    )}

                    {mode === 'signup' && (
                        <div className="auth-card">
                            <div className="card-header">
                                <h2>Open an account</h2>
                                <p>Join the ledger in seconds. Starter balance included.</p>
                            </div>

                            {signupError && <div className="alert alert-error">{signupError}</div>}

                            {signupSuccess && (
                                <div className="alert alert-success">
                                    <p className="font-semibold">Registration Complete!</p>
                                    <p>{signupSuccess}</p>
                                    <button
                                        onClick={() => {
                                            setMode('login');
                                            // Optionally pre-fill username
                                            setLoginUsername(fullName.toLowerCase().replace(/\s+/g, '').substring(0, 10));
                                        }}
                                        className="action-btn-success"
                                    >
                                        Proceed to Login
                                    </button>
                                </div>
                            )}

                            {!signupSuccess && (
                                <form onSubmit={handleSignupSubmit} className="form-group-container">
                                    <div className="form-grid">
                                        <div className="input-block">
                                            <label>Full Name</label>
                                            <div className="input-wrapper">
                                                <input
                                                    type="text"
                                                    required
                                                    placeholder="Alexandra Smith"
                                                    value={fullName}
                                                    onChange={(e) => setFullName(e.target.value)}
                                                />
                                            </div>
                                        </div>

                                        <div className="input-block">
                                            <label>Email address</label>
                                            <div className="input-wrapper">
                                                <input
                                                    type="email"
                                                    required
                                                    placeholder="alex@gmail.com"
                                                    value={email}
                                                    onChange={(e) => setEmail(e.target.value)}
                                                />
                                            </div>
                                        </div>
                                    </div>

                                    <div className="form-grid">
                                        <div className="input-block">
                                            <label>Phone Number</label>
                                            <div className="input-wrapper">
                                                <input
                                                    type="tel"
                                                    required
                                                    placeholder="+1 (555) 000-0000"
                                                    value={phone}
                                                    onChange={(e) => setPhone(e.target.value)}
                                                />
                                            </div>
                                        </div>

                                        <div className="input-block">
                                            <label>Age</label>
                                            <input
                                                type="number"
                                                required
                                                min="1"
                                                placeholder="24"
                                                value={age}
                                                onChange={(e) => setAge(e.target.value === '' ? '' : Number(e.target.value))}
                                            />
                                        </div>
                                    </div>

                                    <div className="form-grid">
                                        <div className="input-block">
                                            <label>Gender</label>
                                            <select value={gender} onChange={(e) => setGender(e.target.value)}>
                                                <option>Male</option>
                                                <option>Female</option>
                                                <option>Other</option>
                                            </select>
                                        </div>

                                        <div className="input-block">
                                            <label>Account Type</label>
                                            <select className="select-highlight" value={accountType} onChange={(e) => setAccountType(e.target.value)}>
                                                <option value="Savings">Savings Ledger</option>
                                                <option value="Current">Current / Business</option>
                                            </select>
                                        </div>
                                    </div>

                                    <div className="input-block">
                                        <label>Secure Password</label>
                                        <div className="input-wrapper">
                                            <input
                                                type="password"
                                                required
                                                placeholder="Min 6 characters"
                                                value={password}
                                                onChange={(e) => setPassword(e.target.value)}
                                            />
                                        </div>
                                        <span className="input-hint">Your passwords are cryptographic strings preserved locally.</span>
                                    </div>

                                    <button type="submit" className="submit-btn" disabled={signupLoading}>
                                        {signupLoading ? 'Creating account...' : 'Open Account Instantly'}
                                    </button>
                                </form>
                            )}

                            <div className="card-footer">
                                <span>Already registered?</span>
                                <button
                                    onClick={() => {
                                        setMode('login');
                                        setLoginError('');
                                    }}
                                    className="link-btn font-semibold"
                                >
                                    Log back in
                                </button>
                            </div>
                        </div>
                    )}

                </div>
            </div>
        </div>
    );
}
/**
 * @typedef {'Savings' | 'Current'} AccountType
 */

/**
 * @typedef {Object} Customer
 * @property {string} id
 * @property {string} fullName
 * @property {string} username
 * @property {string} email
 * @property {string} phone
 * @property {number} age
 * @property {string} gender
 * @property {AccountType} accountType
 * @property {string} accountNumber
 * @property {number} balance
 * @property {string} [password] - Optional for security, but needed for mock credential validation
 * @property {string} createdAt
 */

/**
 * @typedef {Object} Transaction
 * @property {string} id
 * @property {string} customerId
 * @property {string} accountNumber
 * @property {'Deposit' | 'Withdrawal'} type
 * @property {number} amount
 * @property {string} date
 * @property {string} message
 */

/**
 * @typedef {'login' | 'signup' | 'forgot_password'} AuthMode
 */

/**
 * @typedef {Object} AuthSession
 * @property {'admin' | 'customer'} role
 * @property {string} [userId] - If customer
 * @property {string} username
 */

// Optional: export an empty object so the file can be imported as a module
export const types = {};
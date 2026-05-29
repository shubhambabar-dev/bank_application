import { create } from 'zustand';
import { persist } from 'zustand/middleware';

// Authentication Store
export const useAuthStore = create(
  persist(
    (set) => ({
      user: null,           // { id, name, role, accountNumber? }
      isAuthenticated: false,

      login: (userData) => {
        set({
          user: userData,
          isAuthenticated: true,
        });
      },

      logout: () => {
        set({ user: null, isAuthenticated: false });
      },

      updateUser: (updates) => {
        set((state) => ({
          user: state.user ? { ...state.user, ...updates } : null,
        }));
      },
    }),
    {
      name: 'apex_bank_session',
      getStorage: () => localStorage,
    }
  )
);
// Customer Info Store
export const useCustomerStore = create(
  persist(
    (set) => ({
      account: null,
      transactions: [],

      setAccount: (accountData) => {
        set({ account: accountData });
      },

      setTransactions: (transactionData) => {
        set({ transactions: transactionData });
      },

      clearCustomerInfo: () => {
        set({ account: null, transactions: [] });
      },
    }),
    {
      name: 'apex_bank_customer_info',
      getStorage: () => localStorage,
    }
  )
);
export const useAdminStore = create(
  persist(
    (set) => ({
      customers: [],

      // Set all customers
      setCustomers: (customerList) => {
        set({ customers: customerList });
      },

      // Add new customer
      addCustomer: (customerData) => {
        set((state) => ({
          customers: [...state.customers, customerData],
        }));
      },

      // Update customer by account number
      updateCustomer: (accno, updatedData) => {
        set((state) => ({
          customers: state.customers.map((customer) =>
            customer.accno === accno
              ? { ...customer, ...updatedData }
              : customer
          ),
        }));
      },

      // Delete customer by account number
      deleteCustomer: (accno) => {
        set((state) => ({
          customers: state.customers.filter(
            (customer) => customer.accno !== accno
          ),
        }));
      },

      // Clear all customers
      clearCustomers: () => {
        set({ customers: [] });
      },
    }),
    {
      name: 'apex_bank_admin_store',
      getStorage: () => localStorage,
    }
  )
);
package com.bank.service;

import com.bank.dto.CreateRequest;
import com.bank.dto.CustomerReponse;
import com.bank.entity.Account;
import com.bank.entity.TraHistory;
import com.bank.entity.User;
import java.util.List;

/**
 * Bank service interface - core banking operations only.
 * Authentication moved to AuthService.
 */
public interface BankService {
    User createAccount(CreateRequest user);
    Account getAccountByNo(Long accno);
    Account getAccountByUserId(Integer id);
    Double checkBalance(Long accno);
    Account deposit(Long accno, Double amount);
    Account withdraw(Long accno, Double amount);
    List<TraHistory> getTransactionHistory(Long accno);
    User searchCustomer(Long accno);
    List<CustomerReponse> getAllCustomers();
    User updateCustomer(Long accno, User updatedUser);
    /**
     * Get customer profile by email (for authenticated user's "my account" endpoint).
     */
    CustomerReponse getProfileByEmail(String email);

    /**
     * Get transaction history for the authenticated customer's own account.
     */
    List<TraHistory> getTransactionsByEmail(String email);

    /**
     * Get user ID by email (for authenticated admin endpoints).
     */
    Integer getUserIdByEmail(String email);

    /**
     * Transfer funds from one account to another.
     * Atomic debit/credit operation.
     * @param fromAccno Source account number
     * @param toAccno Destination account number
     * @param amount Amount to transfer
     * @return Updated source account after transfer
     */
    Account transfer(Long fromAccno, Long toAccno, Double amount);

    /**
     * Get user by email (for authenticated operations).
     */
    User getUserByEmail(String email);

    /**
     * Update customer profile by email.
     * Only allows updating profile fields (fullName, dob, contact, age, gender).
     * Does not allow changing email, password, role, balance, or other protected fields.
     * @param email The authenticated user's email
     * @param updatedUser User object with fields to update
     * @return Updated user
     */
    User updateProfileByEmail(String email, User updatedUser);

    /**
     * Get a single customer by user ID.
     * @param id User ID
     * @return CustomerReponse for the user
     */
    CustomerReponse getCustomerById(Integer id);

    /**
     * Update customer status.
     * @param id User ID
     * @param status New status ("ACTIVE" or "INACTIVE")
     * @return Updated CustomerReponse
     */
    CustomerReponse updateCustomerStatus(Integer id, String status);

    /**
     * Get all transactions for admin view.
     * @return List of all transactions
     */
    List<TraHistory> getAllTransactions();
}
package com.bank.service;

import com.bank.dto.CreateRequest;
import com.bank.dto.CustomerReponse;
import com.bank.dto.TransactionDto;
import com.bank.entity.Account;
import com.bank.entity.TraHistory;
import com.bank.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Bank service interface - core banking operations only.
 * Authentication moved to AuthService.
 */
public interface BankService {
    User createAccount(CreateRequest user);
    Account getAccountByNo(Long accno);
    Account getAccountByNoAndVerifyOwnership(Long accno, String email);
    Account getAccountByUserId(Integer id);
    Account getAccountByUserIdAndVerifyOwnership(Integer id, String email);
    Double checkBalance(Long accno);
    Double checkBalanceWithOwnership(Long accno, String email);
    Account deposit(Long accno, Double amount);
    Account depositWithOwnershipVerification(Long accno, Double amount, String email);
    Account withdraw(Long accno, Double amount);
    Account withdrawWithOwnershipVerification(Long accno, Double amount, String email);
    List<TraHistory> getTransactionHistory(Long accno);
    List<TraHistory> getTransactionHistoryWithOwnership(Long accno, String email);
    Page<TraHistory> getTransactionHistoryWithPagination(Long accno, String email, Pageable pageable);
    User searchCustomer(Long accno);
    User searchCustomerWithOwnership(Long accno, String email);
    List<CustomerReponse> getAllCustomers();
    Page<CustomerReponse> getAllCustomersPaginated(Pageable pageable);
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
     * Get paginated transaction history for the authenticated customer's own account.
     */
    Page<TraHistory> getTransactionsByEmail(String email, Pageable pageable);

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
     * Get all transactions for admin view with pagination.
     * @param pageable Pagination parameters
     * @return Page of all transactions
     */
    Page<TraHistory> getAllTransactions(Pageable pageable);

    /**
     * Get all transactions as DTOs for admin view with pagination.
     * @param pageable Pagination parameters
     * @return Page of TransactionDto objects
     */
    Page<TransactionDto> getAllTransactionsAsDto(Pageable pageable);

    /**
     * Get transaction history as DTOs for customer pagination.
     * @param accno Account number to verify ownership
     * @param email Authenticated user's email for ownership verification
     * @param pageable Pagination parameters
     * @return Page of TransactionDto objects
     */
    Page<TransactionDto> getTransactionHistoryWithPaginationAsDto(Long accno, String email, Pageable pageable);

    /**
     * Get customer's transactions as DTOs.
     * @param email Authenticated user's email
     * @param pageable Pagination parameters
     * @return Page of TransactionDto objects
     */
    Page<TransactionDto> getTransactionsByEmailAsDto(String email, Pageable pageable);
}
package com.bank.service;

import com.bank.dto.CreateRequest;
import com.bank.dto.CustomerReponse;
import com.bank.dto.TransactionDto;
import com.bank.entity.Account;
import com.bank.entity.AccountType;
import com.bank.entity.Role;
import com.bank.entity.TraHistory;
import com.bank.entity.User;
import com.bank.exception.BusinessException;
import com.bank.exception.DuplicateUserException;
import com.bank.exception.ResourceNotFoundException;
import com.bank.repository.BankRepository;
import com.bank.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.function.Function;

@Service
@Transactional
public class BankServiceImpl implements BankService {


    private final UserRepository userRepository;


    private final BankRepository bankRepository;

    public BankServiceImpl(UserRepository userRepository, BankRepository bankRepository) {
        this.userRepository = userRepository;
        this.bankRepository = bankRepository;
    }

    private String getCurrentDate() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public User createAccount(CreateRequest user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new DuplicateUserException("Username already exists.");
        }
        User newUser  = new User();
        // Force CUSTOMER role for public registration - admins must be created separately
        newUser.setRole(Role.CUSTOMER);
        newUser.setEmail(user.getEmail());
        newUser.setAge(user.getAge());
        newUser.setContact(user.getContact());
        newUser.setFullName(user.getFullName());
        newUser.setGender(user.getGender());

        // Password hashing is now done in AuthService
        // This method is kept for backward compatibility but should not be used directly
        // for new registrations. Use AuthService.register() instead.

        // Handle sequential Account generation
        Long maxAccNo = bankRepository.findAll().stream()
                .map(Account::getAccno)
                .max(Long::compare)
                .orElse(501011223340L);

        Account account = new Account();
        account.setBalance(0.0);
        account.setAccountType(user.getAccountType());

        account.setAccno(maxAccNo + 1);
        account.setUser(newUser);
        newUser.setAccount(account);

        return userRepository.save(newUser);
    }

    @Override
    public Account getAccountByNo(Long accno) {
        return bankRepository.findByAccno(accno)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found."));
    }

    /**
     * Get account by account number and verify it belongs to the authenticated customer.
     * @param accno Account number to look up
     * @param email Authenticated user's email (used to verify ownership)
     * @return Account if owned by the authenticated user
     * @throws ResourceNotFoundException if account not found
     * @throws BusinessException if account doesn't belong to authenticated user
     */
    @Transactional(readOnly = true)
    public Account getAccountByNoAndVerifyOwnership(Long accno, String email) {
        Account account = bankRepository.findByAccno(accno)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found."));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (!Role.CUSTOMER.equals(user.getRole())) {
            throw new BusinessException("Access denied. Customer role required.");
        }

        if (!account.equals(user.getAccount())) {
            throw new BusinessException("Access denied. You do not have permission to access this account.");
        }

        return account;
    }

    /**
     * Get account by user ID and verify it belongs to the authenticated customer.
     * @param userId User ID to look up
     * @param email Authenticated user's email (used to verify ownership)
     * @return Account if owned by the authenticated user
     * @throws ResourceNotFoundException if user not found
     * @throws BusinessException if account doesn't belong to authenticated user
     */
    @Transactional(readOnly = true)
    public Account getAccountByUserIdAndVerifyOwnership(Integer userId, String email) {
        User authenticatedUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (!Role.CUSTOMER.equals(authenticatedUser.getRole())) {
            throw new BusinessException("Access denied. Customer role required.");
        }

        if (!authenticatedUser.getId().equals(userId)) {
            throw new BusinessException("Access denied. You do not have permission to access this account.");
        }

        return bankRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found."));
    }

    @Override
    public Account getAccountByUserId(Integer id) {
        return bankRepository.findByUserId(id).orElseThrow(() -> new ResourceNotFoundException("Account not found."));
    }

    @Override
    public Double checkBalance(Long accno) {
        return getAccountByNo(accno).getBalance();
    }

    @Override
    public Double checkBalanceWithOwnership(Long accno, String email) {
        return getAccountByNoAndVerifyOwnership(accno, email).getBalance();
    }

    @Override
    public Account deposit(Long accno, Double amount) {
        if (amount <= 0) throw new BusinessException("Invalid deposit amount.");
        Account account = getAccountByNo(accno);
        account.setBalance(account.getBalance() + amount);
        account.getTlist().add(new TraHistory("DEPOSIT", amount, getCurrentDate(), account));
        return bankRepository.save(account);
    }

    /**
     * Deposit to account with ownership verification for authenticated customer.
     * @param accno Account number to deposit to
     * @param amount Amount to deposit
     * @param email Authenticated user's email for ownership verification
     * @return Updated account
     */
    @Transactional
    public Account depositWithOwnershipVerification(Long accno, Double amount, String email) {
        if (amount <= 0) throw new BusinessException("Invalid deposit amount.");
        Account account = getAccountByNoAndVerifyOwnership(accno, email);
        account.setBalance(account.getBalance() + amount);
        account.getTlist().add(new TraHistory("DEPOSIT", amount, getCurrentDate(), account));
        return bankRepository.save(account);
    }

    @Override
    public Account withdraw(Long accno, Double amount) {
        Account account = getAccountByNo(accno);
        if (amount <= 0) throw new BusinessException("Invalid withdrawal amount.");
        if (account.getBalance() < amount) throw new BusinessException("Insufficient balance.");
        account.setBalance(account.getBalance() - amount);
        account.getTlist().add(new TraHistory("WITHDRAW", amount, getCurrentDate(), account));
        return bankRepository.save(account);
    }

    /**
     * Withdraw from account with ownership verification for authenticated customer.
     * @param accno Account number to withdraw from
     * @param amount Amount to withdraw
     * @param email Authenticated user's email for ownership verification
     * @return Updated account
     */
    @Transactional
    public Account withdrawWithOwnershipVerification(Long accno, Double amount, String email) {
        if (amount <= 0) throw new BusinessException("Invalid withdrawal amount.");
        Account account = getAccountByNoAndVerifyOwnership(accno, email);
        if (account.getBalance() < amount) throw new BusinessException("Insufficient balance.");
        account.setBalance(account.getBalance() - amount);
        account.getTlist().add(new TraHistory("WITHDRAW", amount, getCurrentDate(), account));
        return bankRepository.save(account);
    }

    @Override
    public List<TraHistory> getTransactionHistory(Long accno) {
        return getAccountByNo(accno).getTlist();
    }

    @Override
    public List<TraHistory> getTransactionHistoryWithOwnership(Long accno, String email) {
        return getAccountByNoAndVerifyOwnership(accno, email).getTlist();
    }

    @Override
    public Page<TraHistory> getTransactionHistoryWithPagination(Long accno, String email, Pageable pageable) {
        Account account = getAccountByNoAndVerifyOwnership(accno, email);
        return bankRepository.findTransactionsByAccountId(account.getId(), pageable);
    }

    @Override
    public User searchCustomer(Long accno) {
        return getAccountByNo(accno).getUser();
    }

    @Override
    public User searchCustomerWithOwnership(Long accno, String email) {
        return getAccountByNoAndVerifyOwnership(accno, email).getUser();
    }

    @Override
    public List<CustomerReponse> getAllCustomers() {

        return userRepository.findByRole(Role.CUSTOMER).stream().map((user)->{
            CustomerReponse newCustomer = new CustomerReponse();
            newCustomer.setAccno(user.getAccount().getAccno());
            newCustomer.setAge(user.getAge());
            newCustomer.setDob(user.getDob());
            newCustomer.setBalance(user.getAccount().getBalance());
            newCustomer.setContact(user.getContact());
            newCustomer.setAccountType(user.getAccount().getAccountType() != null ?
                    user.getAccount().getAccountType().name() : null);
            newCustomer.setEmail(user.getEmail());
            newCustomer.setFullName(user.getFullName());
            newCustomer.setEmail(user.getEmail());
            newCustomer.setGender(user.getGender());
            return newCustomer;
        }).toList();

    }

    @Override
    public Page<CustomerReponse> getAllCustomersPaginated(Pageable pageable) {

        return userRepository.findByRole(Role.CUSTOMER, pageable).map(user -> {
            CustomerReponse newCustomer = new CustomerReponse();
            newCustomer.setAccno(user.getAccount().getAccno());
            newCustomer.setAge(user.getAge());
            newCustomer.setDob(user.getDob());
            newCustomer.setBalance(user.getAccount().getBalance());
            newCustomer.setContact(user.getContact());
            newCustomer.setAccountType(user.getAccount().getAccountType() != null ?
                    user.getAccount().getAccountType().name() : null);
            newCustomer.setEmail(user.getEmail());
            newCustomer.setFullName(user.getFullName());
            newCustomer.setEmail(user.getEmail());
            newCustomer.setGender(user.getGender());
            return newCustomer;
        });

    }

    @Override
    public User updateCustomer(Long accno, User updatedUser) {
        Account account = getAccountByNo(accno);
        User existingUser = account.getUser();

        existingUser.setFullName(updatedUser.getFullName());
        existingUser.setDob(updatedUser.getDob());
        existingUser.setContact(updatedUser.getContact());
        existingUser.setAge(updatedUser.getAge());
        existingUser.setGender(updatedUser.getGender());

        if (updatedUser.getAccount() != null) {
            account.setAccountType(updatedUser.getAccount().getAccountType());
        }

        return userRepository.save(existingUser);
    }

    @Override
    public CustomerReponse getProfileByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (!Role.CUSTOMER.equals(user.getRole())) {
            throw new BusinessException("Access denied. Customer role required.");
        }

        if (user.getAccount() == null) {
            throw new BusinessException("Account not found for user.");
        }

        CustomerReponse response = new CustomerReponse();
        response.setAccno(user.getAccount().getAccno());
        response.setAge(user.getAge());
        response.setDob(user.getDob());
        response.setBalance(user.getAccount().getBalance());
        response.setContact(user.getContact());
        response.setAccountType(user.getAccount().getAccountType() != null ?
                user.getAccount().getAccountType().name() : null);
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setGender(user.getGender());

        return response;
    }

    @Override
    public List<TraHistory> getTransactionsByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (!Role.CUSTOMER.equals(user.getRole())) {
            throw new BusinessException("Access denied. Customer role required.");
        }

        if (user.getAccount() == null) {
            throw new BusinessException("Account not found for user.");
        }

        return getTransactionHistory(user.getAccount().getAccno());
    }

    @Override
    public Page<TraHistory> getTransactionsByEmail(String email, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (!Role.CUSTOMER.equals(user.getRole())) {
            throw new BusinessException("Access denied. Customer role required.");
        }

        if (user.getAccount() == null) {
            throw new BusinessException("Account not found for user.");
        }

        return bankRepository.findTransactionsByAccountId(user.getAccount().getId(), pageable);
    }

    @Override
    public Integer getUserIdByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(User::getId)
                .orElse(null);
    }

    @Override
    @Transactional
    public Account transfer(Long fromAccno, Long toAccno, Double amount) {
        if (amount <= 0) {
            throw new BusinessException("Invalid transfer amount.");
        }

        // Get source account
        Account fromAccount = getAccountByNo(fromAccno);

        // Get destination account
        Account toAccount = bankRepository.findByAccno(toAccno)
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found."));

        // Check sufficient balance
        if (fromAccount.getBalance() < amount) {
            throw new BusinessException("Insufficient balance.");
        }

        // Debit source account
        fromAccount.setBalance(fromAccount.getBalance() - amount);
        fromAccount.getTlist().add(new TraHistory("TRANSFER_OUT", amount, getCurrentDate(), fromAccount));

        // Credit destination account
        toAccount.setBalance(toAccount.getBalance() + amount);
        toAccount.getTlist().add(new TraHistory("TRANSFER_IN", amount, getCurrentDate(), toAccount));

        // Save both accounts
        bankRepository.save(fromAccount);
        bankRepository.save(toAccount);

        return fromAccount;
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    @Override
    public User updateProfileByEmail(String email, User updatedUser) {
        User existingUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        // Only update profile fields - do NOT allow changing:
        // - email (identity)
        // - password (authentication)
        // - role (authorization)
        // - passwordHashVersion (authentication)
        if (updatedUser.getFullName() != null) {
            existingUser.setFullName(updatedUser.getFullName());
        }
        if (updatedUser.getDob() != null) {
            existingUser.setDob(updatedUser.getDob());
        }
        if (updatedUser.getContact() != null) {
            existingUser.setContact(updatedUser.getContact());
        }
        if (updatedUser.getAge() != 0) {
            existingUser.setAge(updatedUser.getAge());
        }
        if (updatedUser.getGender() != null) {
            existingUser.setGender(updatedUser.getGender());
        }

        return userRepository.save(existingUser);
    }

    @Override
    public CustomerReponse getCustomerById(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));

        if (user.getAccount() == null) {
            throw new BusinessException("Account not found for customer.");
        }

        CustomerReponse response = new CustomerReponse();
        response.setAccno(user.getAccount().getAccno());
        response.setAge(user.getAge());
        response.setDob(user.getDob());
        response.setBalance(user.getAccount().getBalance());
        response.setContact(user.getContact());
        response.setAccountType(user.getAccount().getAccountType() != null ?
                user.getAccount().getAccountType().name() : null);
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setGender(user.getGender());

        return response;
    }

    @Override
    public CustomerReponse updateCustomerStatus(Integer id, String status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found."));

        user.setStatus(status);
        User savedUser = userRepository.save(user);

        CustomerReponse response = new CustomerReponse();
        response.setAccno(savedUser.getAccount().getAccno());
        response.setAge(savedUser.getAge());
        response.setDob(savedUser.getDob());
        response.setBalance(savedUser.getAccount().getBalance());
        response.setContact(savedUser.getContact());
        response.setAccountType(savedUser.getAccount().getAccountType() != null ?
                savedUser.getAccount().getAccountType().name() : null);
        response.setEmail(savedUser.getEmail());
        response.setFullName(savedUser.getFullName());
        response.setGender(savedUser.getGender());

        return response;
    }

    @Override
    public Page<TraHistory> getAllTransactions(Pageable pageable) {
        // Use database-level pagination for transactions
        return bankRepository.findAllTransactions(pageable);
    }

    @Override
    public Page<TransactionDto> getAllTransactionsAsDto(Pageable pageable) {
        Page<TraHistory> transactions = bankRepository.findAllTransactions(pageable);
        return transactions.map(this::convertToDto);
    }

    @Override
    public Page<TransactionDto> getTransactionHistoryWithPaginationAsDto(Long accno, String email, Pageable pageable) {
        Account account = getAccountByNoAndVerifyOwnership(accno, email);
        Page<TraHistory> transactions = bankRepository.findTransactionsByAccountId(account.getId(), pageable);
        return transactions.map(t -> new TransactionDto(
                t.getTid(),
                t.getTraType(),
                t.getTraAmount(),
                t.getTraDate(),
                account.getAccno()
        ));
    }

    @Override
    public Page<TransactionDto> getTransactionsByEmailAsDto(String email, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (!Role.CUSTOMER.equals(user.getRole())) {
            throw new BusinessException("Access denied. Customer role required.");
        }

        if (user.getAccount() == null) {
            throw new BusinessException("Account not found for user.");
        }

        Account account = user.getAccount();
        Page<TraHistory> transactions = bankRepository.findTransactionsByAccountId(account.getId(), pageable);
        return transactions.map(t -> new TransactionDto(
                t.getTid(),
                t.getTraType(),
                t.getTraAmount(),
                t.getTraDate(),
                account.getAccno()
        ));
    }

    private TransactionDto convertToDto(TraHistory t) {
        Long accno = t.getAccount() != null ? t.getAccount().getAccno() : null;
        return new TransactionDto(
                t.getTid(),
                t.getTraType(),
                t.getTraAmount(),
                t.getTraDate(),
                accno
        );
    }
}
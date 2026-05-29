package com.bank.service;

import com.bank.dto.CreateRequest;
import com.bank.dto.CustomerReponse;
import com.bank.entity.Account;
import com.bank.entity.TraHistory;
import com.bank.entity.User;
import com.bank.repository.BankRepository;
import com.bank.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class BankServiceImpl implements BankService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BankRepository bankRepository;

    private String getCurrentDate() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Override
    public User createAccount(CreateRequest user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Username already exists.");
        }
        User newUser  = new User();
        if (user.getRole() == null) {
            newUser.setRole("CUSTOMER");
        }
        newUser.setEmail(user.getEmail());
        newUser.setAge(user.getAge());
        newUser.setContact(user.getContact());
        newUser.setFullName(user.getFullName());
        newUser.setGender(user.getGender());

        // Handle sequential Account generation
        Long maxAccNo = bankRepository.findAll().stream()
                .map(Account::getAccno)
                .max(Long::compare)
                .orElse(501011223340L); // Starts near your UI wireframe base sample

        Account account = newUser.getAccount();
        account = new Account();
        account.setBalance(0.0);
        account.setAccountType(user.getAccountType());


        account.setAccno(maxAccNo + 1);
        account.setUser(newUser);
        newUser.setAccount(account);

        return userRepository.save(newUser);
    }

    @Override
    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found."));
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid Customer Credentials.");
        }
        return user;
    }

    @Override
    public User adminLogin(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Admin not found."));
        if (!user.getPassword().equals(password) || !"ADMIN".equals(user.getRole())) {
            throw new RuntimeException("Invalid Admin Credentials.");
        }
        return user;
    }

    @Override
    public Account getAccountByNo(Long accno) {
        return bankRepository.findByAccno(accno)
                .orElseThrow(() -> new RuntimeException("Account not found."));
    }

    @Override
    public Account getAccountByUserId(Integer id) {
        return bankRepository.findByUserId(id).orElseThrow(() -> new RuntimeException("Account not found."));
    }


    @Override
    public Double checkBalance(Long accno) {
        return getAccountByNo(accno).getBalance();
    }

    @Override
    public Account deposit(Long accno, Double amount) {
        if (amount <= 0) throw new RuntimeException("Invalid deposit amount.");
        Account account = getAccountByNo(accno);
        account.setBalance(account.getBalance() + amount);
        account.getTlist().add(new TraHistory("DEPOSIT", amount, getCurrentDate()));
        return bankRepository.save(account);
    }

    @Override
    public Account withdraw(Long accno, Double amount) {
        Account account = getAccountByNo(accno);
        if (amount <= 0) throw new RuntimeException("Invalid withdrawal amount.");
        if (account.getBalance() < amount) throw new RuntimeException("Insufficient balance.");
        account.setBalance(account.getBalance() - amount);
        account.getTlist().add(new TraHistory("WITHDRAW", amount, getCurrentDate()));
        return bankRepository.save(account);
    }

    @Override
    public List<TraHistory> getTransactionHistory(Long accno) {
        return getAccountByNo(accno).getTlist();
    }

    @Override
    public User searchCustomer(Long accno) {
        return getAccountByNo(accno).getUser();
    }

    @Override
    public List<CustomerReponse> getAllCustomers(Integer id) {
        User admin = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Account not found."));
        if(admin.getRole().equals("CUSTOMER")){
            throw new RuntimeException("Account not found.");
        }
        return userRepository.findByRole("CUSTOMER").stream().map((user)->{
            CustomerReponse newCustomer = new CustomerReponse();
            newCustomer.setAccno(user.getAccount().getAccno());
            newCustomer.setAge(user.getAge());
            newCustomer.setDob(user.getDob());
            newCustomer.setBalance(user.getAccount().getBalance());
            newCustomer.setContact(user.getContact());
            newCustomer.setAccountType(user.getAccount().getAccountType());
            newCustomer.setEmail(user.getEmail());
            newCustomer.setFullName(user.getFullName());
            newCustomer.setEmail(user.getEmail());
            newCustomer.setGender(user.getGender());
            return newCustomer;
        }).toList();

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

}
package com.bank.service;

import com.bank.dto.CreateRequest;
import com.bank.dto.CustomerReponse;
import com.bank.entity.Account;
import com.bank.entity.TraHistory;
import com.bank.entity.User;
import java.util.List;

public interface BankService {
    User createAccount(CreateRequest user);
    User login(String username, String password);
    User adminLogin(String username, String password);
    Account getAccountByNo(Long accno);
    Account getAccountByUserId(Integer id);
    Double checkBalance(Long accno);
    Account deposit(Long accno, Double amount);
    Account withdraw(Long accno, Double amount);
    List<TraHistory> getTransactionHistory(Long accno);
    User searchCustomer(Long accno);
    List<CustomerReponse> getAllCustomers(Integer id);
    User updateCustomer(Long accno, User updatedUser);
}
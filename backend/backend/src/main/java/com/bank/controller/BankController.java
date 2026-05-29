package com.bank.controller;

import com.bank.dto.CreateRequest;
import com.bank.entity.Account;
import com.bank.entity.User;
import com.bank.service.BankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/bank")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class BankController {

    @Autowired
    private BankService bankService;

    @PostMapping("/customer/register")
    public ResponseEntity<?> register(@RequestBody CreateRequest user) {
        try {
            return ResponseEntity.ok(bankService.createAccount(user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        try {
            return ResponseEntity.ok(bankService.login(credentials.get("email"), credentials.get("password")));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/admin/login")
    public ResponseEntity<?> adminLogin(@RequestBody Map<String, String> credentials) {
        try {
            return ResponseEntity.ok(bankService.adminLogin(credentials.get("username"), credentials.get("password")));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/customer/profile/{accno}")
    public ResponseEntity<?> viewProfile(@PathVariable Long accno) {
        try {
            return ResponseEntity.ok(bankService.searchCustomer(accno));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/customer/balance/{accno}")
    public ResponseEntity<?> checkBalance(@PathVariable Long accno) {
        try {
            return ResponseEntity.ok(Map.of("balance", bankService.checkBalance(accno)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/customer/deposit")
    public ResponseEntity<?> deposit(@RequestBody Map<String, Object> data) {
        try {
            Long accno = Long.parseLong(data.get("accno").toString());
            Double amount = Double.parseDouble(data.get("amount").toString());
            return ResponseEntity.ok(bankService.deposit(accno, amount));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/customer/account/{accno}")
    public ResponseEntity<?> account(@PathVariable Long accno) {
        try {
            return ResponseEntity.ok(bankService.getAccountByNo(accno));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @GetMapping("/customer/account/{id}/id")
    public ResponseEntity<?> accountById(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(bankService.getAccountByUserId(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/customer/withdraw")
    public ResponseEntity<?> withdraw(@RequestBody Map<String, Object> data) {
        try {
            Long accno = Long.parseLong(data.get("accno").toString());
            Double amount = Double.parseDouble(data.get("amount").toString());
            return ResponseEntity.ok(bankService.withdraw(accno, amount));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/customer/transactions/{accno}")
    public ResponseEntity<?> getTransactions(@PathVariable Long accno) {
        try {
            return ResponseEntity.ok(bankService.getTransactionHistory(accno));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/admin/search/{accno}")
    public ResponseEntity<?> searchCustomer(@PathVariable Long accno) {
        try {
            return ResponseEntity.ok(bankService.searchCustomer(accno));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @GetMapping("/admin/customers/{id}")
    public ResponseEntity<?> getAllCustomers(@PathVariable Integer id){
        return ResponseEntity.ok(bankService.getAllCustomers(id));
    }

    @PutMapping("/admin/update/{accno}")
    public ResponseEntity<?> updateCustomer(@PathVariable Long accno, @RequestBody User user) {
        try {
            return ResponseEntity.ok(bankService.updateCustomer(accno, user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
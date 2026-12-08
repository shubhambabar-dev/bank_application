package com.bank.controller;

import com.bank.entity.User;
import com.bank.service.BankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Bank controller - core banking operations only.
 * Authentication endpoints moved to AuthController.
 */
@RestController
@RequestMapping("/api/bank")
public class BankController {

    @Autowired
    private BankService bankService;

    // ==================== BANKING ENDPOINTS ====================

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
        try {
            return ResponseEntity.ok(bankService.getAllCustomers(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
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
package com.bank.controller;

import com.bank.dto.CustomerReponse;
import com.bank.entity.Account;
import com.bank.entity.User;
import com.bank.service.BankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PostMapping("/customer/transfer")
    public ResponseEntity<?> transfer(
            @AuthenticationPrincipal String email,
            @RequestBody Map<String, Object> data) {
        try {
            // Get source account from authenticated user
            User user = bankService.getUserByEmail(email);
            Account sourceAccount = user.getAccount();
            Long fromAccno = sourceAccount.getAccno();

            // Parse transfer details
            Long toAccno = Long.parseLong(data.get("toAccno").toString());
            Double amount = Double.parseDouble(data.get("amount").toString());

            Account result = bankService.transfer(fromAccno, toAccno, amount);
            return ResponseEntity.ok(Map.of(
                    "accno", result.getAccno(),
                    "balance", result.getBalance(),
                    "message", "Transfer successful"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/customer/my-account")
    public ResponseEntity<?> getMyAccount(@AuthenticationPrincipal String email) {
        try {
            CustomerReponse profile = bankService.getProfileByEmail(email);
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/customer/my-transactions")
    public ResponseEntity<?> getMyTransactions(@AuthenticationPrincipal String email) {
        try {
            return ResponseEntity.ok(bankService.getTransactionsByEmail(email));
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

    @PutMapping("/customer/my-profile")
    public ResponseEntity<?> updateMyProfile(
            @AuthenticationPrincipal String email,
            @RequestBody User updatedUser) {
        try {
            User result = bankService.updateProfileByEmail(email, updatedUser);
            return ResponseEntity.ok(Map.of(
                    "message", "Profile updated successfully",
                    "user", Map.of(
                            "fullName", result.getFullName(),
                            "email", result.getEmail(),
                            "dob", result.getDob(),
                            "contact", result.getContact(),
                            "age", result.getAge(),
                            "gender", result.getGender()
                    )
            ));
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

    // ==================== ADMIN ENDPOINTS ====================

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/search/{accno}")
    public ResponseEntity<?> searchCustomer(@PathVariable Long accno) {
        try {
            return ResponseEntity.ok(bankService.searchCustomer(accno));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/customers/{id}")
    public ResponseEntity<?> getCustomerById(@PathVariable Integer id){
        try {
            return ResponseEntity.ok(bankService.getCustomerById(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/customers")
    public ResponseEntity<?> getAllCustomers(){
        try {
            return ResponseEntity.ok(bankService.getAllCustomers());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/update/{accno}")
    public ResponseEntity<?> updateCustomer(@PathVariable Long accno, @RequestBody User user) {
        try {
            return ResponseEntity.ok(bankService.updateCustomer(accno, user));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/admin/customers/{id}/status")
    public ResponseEntity<?> updateCustomerStatus(
            @PathVariable Integer id,
            @RequestBody Map<String, String> statusData) {
        try {
            String status = statusData.get("status");
            if (status == null || (!status.equals("ACTIVE") && !status.equals("INACTIVE"))) {
                return ResponseEntity.badRequest().body("Status must be 'ACTIVE' or 'INACTIVE'");
            }
            CustomerReponse result = bankService.updateCustomerStatus(id, status);
            return ResponseEntity.ok(Map.of(
                    "message", "Customer status updated",
                    "status", result.getEmail(), // include email as identifier
                    "newStatus", status
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/transactions")
    public ResponseEntity<?> getAllTransactions() {
        try {
            return ResponseEntity.ok(bankService.getAllTransactions());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
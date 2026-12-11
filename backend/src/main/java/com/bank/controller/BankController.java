    package com.bank.controller;

    import com.bank.dto.CustomerReponse;
    import com.bank.dto.DepositRequest;
    import com.bank.dto.TransferRequest;
    import com.bank.dto.WithdrawRequest;
    import com.bank.dto.TransactionDto;
    import com.bank.entity.Account;
    import com.bank.entity.User;
    import com.bank.service.BankService;
    import jakarta.validation.Valid;
    import jakarta.validation.constraints.Positive;
    import jakarta.validation.constraints.PositiveOrZero;
    import org.springframework.data.domain.Page;
    import org.springframework.data.domain.PageRequest;
    import org.springframework.data.domain.Pageable;
    import org.springframework.data.domain.Sort;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.core.annotation.AuthenticationPrincipal;
    import org.springframework.security.access.prepost.PreAuthorize;
    import org.springframework.web.bind.annotation.*;

    import java.util.Map;

    /**
     * Bank controller - core banking operations only.
     * Authentication endpoints moved to AuthController.
     *
     * All exceptions are handled centrally by GlobalExceptionHandler.
     */
    @RestController
    @RequestMapping("/api/bank")
    public class BankController {

        private final BankService bankService;

        public BankController(BankService bankService) {
            this.bankService = bankService;
        }


        // ==================== BANKING ENDPOINTS ====================

        @PostMapping("/customer/transfer")
        public ResponseEntity<?> transfer(
                @AuthenticationPrincipal String email,
                @Valid @RequestBody TransferRequest request) {

            // Get source account from authenticated user
            User user = bankService.getUserByEmail(email);
            Account sourceAccount = user.getAccount();
            Long fromAccno = sourceAccount.getAccno();

            Account result = bankService.transfer(fromAccno, request.getToAccno(), request.getAmount());
            return ResponseEntity.ok(Map.of(
                    "accno", result.getAccno(),
                    "balance", result.getBalance(),
                    "message", "Transfer successful"
            ));
        }

        @GetMapping("/customer/my-account")
        public ResponseEntity<?> getMyAccount(@AuthenticationPrincipal String email) {
            CustomerReponse profile = bankService.getProfileByEmail(email);
            return ResponseEntity.ok(profile);
        }

        @GetMapping("/customer/my-transactions")
        public ResponseEntity<Page<TransactionDto>> getMyTransactions(
                @AuthenticationPrincipal String email,
                @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                @RequestParam(defaultValue = "20") @Positive int size) {

            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "tid"));
            Page<TransactionDto> transactions = bankService.getTransactionsByEmailAsDto(email, pageable);
            return ResponseEntity.ok(transactions);
        }

        @GetMapping("/customer/profile/{accno}")
        public ResponseEntity<?> viewProfile(@AuthenticationPrincipal String email, @PathVariable Long accno) {
            return ResponseEntity.ok(bankService.searchCustomerWithOwnership(accno, email));
        }

        @PutMapping("/customer/my-profile")
        public ResponseEntity<?> updateMyProfile(
                @AuthenticationPrincipal String email,
                @RequestBody User updatedUser) {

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
        }

        @GetMapping("/customer/balance/{accno}")
        public ResponseEntity<?> checkBalance(@AuthenticationPrincipal String email, @PathVariable Long accno) {
            return ResponseEntity.ok(Map.of("balance", bankService.checkBalanceWithOwnership(accno, email)));
        }

        @PostMapping("/customer/deposit")
        public ResponseEntity<?> deposit(@AuthenticationPrincipal String email, @Valid @RequestBody DepositRequest request) {
            return ResponseEntity.ok(bankService.depositWithOwnershipVerification(request.getAccno(), request.getAmount(), email));
        }

        @GetMapping("/customer/account/{accno}")
        public ResponseEntity<?> account(@AuthenticationPrincipal String email, @PathVariable Long accno) {
            return ResponseEntity.ok(bankService.getAccountByNoAndVerifyOwnership(accno, email));
        }

        @GetMapping("/customer/account/{id}/id")
        public ResponseEntity<?> accountById(@AuthenticationPrincipal String email, @PathVariable Integer id) {
            return ResponseEntity.ok(bankService.getAccountByUserIdAndVerifyOwnership(id, email));
        }

        @PostMapping("/customer/withdraw")
        public ResponseEntity<?> withdraw(@AuthenticationPrincipal String email, @Valid @RequestBody WithdrawRequest request) {
            return ResponseEntity.ok(bankService.withdrawWithOwnershipVerification(request.getAccno(), request.getAmount(), email));
        }

        @GetMapping("/customer/transactions/{accno}")
        public ResponseEntity<Page<TransactionDto>> getTransactions(
                @AuthenticationPrincipal String email,
                @PathVariable Long accno,
                @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                @RequestParam(defaultValue = "20") @Positive int size) {

            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "tid"));
            Page<TransactionDto> transactions = bankService.getTransactionHistoryWithPaginationAsDto(accno, email, pageable);
            return ResponseEntity.ok(transactions);
        }

        // ==================== ADMIN ENDPOINTS ====================

        @PreAuthorize("hasRole('ADMIN')")
        @GetMapping("/admin/search/{accno}")
        public ResponseEntity<?> searchCustomer(@PathVariable Long accno) {
            return ResponseEntity.ok(bankService.searchCustomer(accno));
        }

        @PreAuthorize("hasRole('ADMIN')")
        @GetMapping("/admin/customers/{id}")
        public ResponseEntity<?> getCustomerById(@PathVariable Integer id){
            return ResponseEntity.ok(bankService.getCustomerById(id));
        }

        @PreAuthorize("hasRole('ADMIN')")
        @GetMapping("/admin/customers")
        public ResponseEntity<?> getAllCustomers(
                @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                @RequestParam(defaultValue = "20") @Positive int size) {

            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "fullName"));
            Page<CustomerReponse> customers = bankService.getAllCustomersPaginated(pageable);
            return ResponseEntity.ok(customers);
        }

        @PreAuthorize("hasRole('ADMIN')")
        @PutMapping("/admin/update/{accno}")
        public ResponseEntity<?> updateCustomer(@PathVariable Long accno, @RequestBody User user) {
            return ResponseEntity.ok(bankService.updateCustomer(accno, user));
        }

        @PreAuthorize("hasRole('ADMIN')")
        @PatchMapping("/admin/customers/{id}/status")
        public ResponseEntity<?> updateCustomerStatus(
                @PathVariable Integer id,
                @RequestBody Map<String, String> statusData) {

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
        }

        @PreAuthorize("hasRole('ADMIN')")
        @GetMapping("/admin/transactions")
        public ResponseEntity<Page<TransactionDto>> getAllTransactions(
                @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                @RequestParam(defaultValue = "20") @Positive int size) {

            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "tid"));
            Page<TransactionDto> transactions = bankService.getAllTransactionsAsDto(pageable);
            return ResponseEntity.ok(transactions);
        }
    }
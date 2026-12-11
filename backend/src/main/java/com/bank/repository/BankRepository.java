package com.bank.repository;

import com.bank.entity.Account;
import com.bank.entity.TraHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BankRepository extends JpaRepository<Account, Integer> {
    Optional<Account> findByAccno(Long accno);
    Optional<Account> findByUserId(Integer userId);

    @Query("SELECT t FROM TraHistory t ORDER BY t.tid DESC")
    Page<TraHistory> findAllTransactions(Pageable pageable);

    @Query("SELECT t FROM TraHistory t WHERE t.account.id = :accountId ORDER BY t.tid DESC")
    Page<TraHistory> findTransactionsByAccountId(@Param("accountId") Integer accountId, Pageable pageable);
}
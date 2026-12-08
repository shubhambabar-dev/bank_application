package com.bank.repository;

import com.bank.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BankRepository extends JpaRepository<Account, Integer> {
    Optional<Account> findByAccno(Long accno);
    Optional<Account> findByUserId(Integer userId);
}
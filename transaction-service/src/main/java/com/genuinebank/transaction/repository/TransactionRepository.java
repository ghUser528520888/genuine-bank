package com.genuinebank.transaction.repository;

import com.genuinebank.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);
    org.springframework.data.domain.Page<Transaction> findBySourceAccountIdOrTargetAccountId(UUID sourceId, UUID targetId, org.springframework.data.domain.Pageable pageable);
}
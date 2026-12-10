package com.genuinebank.transaction.repository;

import com.genuinebank.transaction.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    @Query("SELECT t FROM Transaction t WHERE " +
           "(:accountId IS NULL OR t.sourceAccountId = :accountId OR t.targetAccountId = :accountId) AND " +
           "(CAST(:status AS text) = '' OR t.status = :status) AND " +
           "(:startDate IS NULL OR t.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR t.createdAt <= :endDate) AND " +
           "(:search = '' OR CAST(t.id AS text) LIKE CONCAT('%', :search, '%') OR CAST(t.amount AS text) LIKE CONCAT('%', :search, '%'))")
    Page<Transaction> findWithFilters(
            @Param("accountId") UUID accountId,
            @Param("status") String status,
            @Param("startDate") Instant startDate,
            @Param("endDate") Instant endDate,
            @Param("search") String search,
            Pageable pageable);
}
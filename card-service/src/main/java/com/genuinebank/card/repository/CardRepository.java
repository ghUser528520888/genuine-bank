package com.genuinebank.card.repository;

import com.genuinebank.card.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, UUID> {
    List<Card> findByCustomerId(UUID customerId);
    Optional<Card> findByIdAndCustomerId(UUID id, UUID customerId);
}

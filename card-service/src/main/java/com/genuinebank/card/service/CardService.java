package com.genuinebank.card.service;

import com.genuinebank.card.dto.CardResponse;
import com.genuinebank.card.entity.Card;
import com.genuinebank.card.exception.CardAlreadyLockedException;
import com.genuinebank.card.exception.CardNotFoundException;
import com.genuinebank.card.repository.CardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CardService {

    private final CardRepository cardRepository;

    public CardService(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    public List<CardResponse> getCardsByCustomer(UUID customerId) {
        return cardRepository.findByCustomerId(customerId).stream()
                .map(CardResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public CardResponse lockCard(UUID id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
        if ("LOCKED".equals(card.getStatus())) {
            throw new CardAlreadyLockedException("Card is already locked");
        }
        card.setStatus("LOCKED");
        cardRepository.save(card);
        return CardResponse.from(card);
    }

    @Transactional
    public CardResponse unlockCard(UUID id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
        card.setStatus("ACTIVE");
        cardRepository.save(card);
        return CardResponse.from(card);
    }
}

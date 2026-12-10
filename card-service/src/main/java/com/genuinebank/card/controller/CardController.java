package com.genuinebank.card.controller;

import com.genuinebank.card.dto.CardResponse;
import com.genuinebank.card.service.CardService;
import com.genuinebank.common.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CardResponse>>> getCards(
            @RequestParam("customerId") UUID customerId) {
        List<CardResponse> cards = cardService.getCardsByCustomer(customerId);
        return ResponseEntity.ok(ApiResponse.success(cards, "Cards retrieved"));
    }

    @PutMapping("/{id}/lock")
    public ResponseEntity<ApiResponse<CardResponse>> lockCard(@PathVariable("id") UUID id) {
        CardResponse card = cardService.lockCard(id);
        return ResponseEntity.ok(ApiResponse.success(card, "Card locked"));
    }

    @PutMapping("/{id}/unlock")
    public ResponseEntity<ApiResponse<CardResponse>> unlockCard(@PathVariable("id") UUID id) {
        CardResponse card = cardService.unlockCard(id);
        return ResponseEntity.ok(ApiResponse.success(card, "Card unlocked"));
    }
}

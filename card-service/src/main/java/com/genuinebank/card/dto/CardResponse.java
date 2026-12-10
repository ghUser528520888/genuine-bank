package com.genuinebank.card.dto;

import com.genuinebank.card.entity.Card;
import com.genuinebank.common.util.PiiMaskUtil;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class CardResponse {
    private UUID id;
    private String cardNumber; // masked last-4 only
    private String cardType;
    private String status;
    private Instant createdAt;

    public static CardResponse from(Card card) {
        return CardResponse.builder()
                .id(card.getId())
                .cardNumber(PiiMaskUtil.maskCardNumber(card.getCardNumber()))
                .cardType(card.getCardType())
                .status(card.getStatus())
                .createdAt(card.getCreatedAt())
                .build();
    }
}

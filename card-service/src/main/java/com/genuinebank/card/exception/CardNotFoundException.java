package com.genuinebank.card.exception;

import com.genuinebank.common.exception.BaseException;

public class CardNotFoundException extends BaseException {

    public CardNotFoundException(String message) {
        super(404, "CARD_NOT_FOUND", message);
    }
}

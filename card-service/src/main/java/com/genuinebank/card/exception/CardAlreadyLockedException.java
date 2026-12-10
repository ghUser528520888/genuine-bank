package com.genuinebank.card.exception;

import com.genuinebank.common.exception.BaseException;

public class CardAlreadyLockedException extends BaseException {

    public CardAlreadyLockedException(String message) {
        super(409, "CARD_ALREADY_LOCKED", message);
    }
}

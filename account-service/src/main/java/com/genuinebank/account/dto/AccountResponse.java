package com.genuinebank.account.dto;

import com.genuinebank.common.util.PiiMaskUtil;
import com.genuinebank.account.entity.Account;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class AccountResponse {
    private UUID id;
    private String accountNumber; // masked
    private String accountType;
    private BigDecimal balance;
    private int version;

    public static AccountResponse from(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(PiiMaskUtil.maskAccountNumber(account.getAccountNumber()))
                .accountType(account.getAccountType())
                .balance(account.getBalance())
                .version(account.getVersion())
                .build();
    }
}
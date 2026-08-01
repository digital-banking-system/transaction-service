package com.bank.transaction.service.feign.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AccountDto {
    private UUID id;
    private String accountNumber;
    private BigDecimal balance;
    private String status; // ACTIVE / INACTIVE / BLOCKED
}

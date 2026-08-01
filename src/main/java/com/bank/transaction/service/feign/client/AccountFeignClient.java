package com.bank.transaction.service.feign.client;

import com.bank.transaction.service.feign.dto.AccountDto;
import com.bank.transaction.service.feign.dto.AccountUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(
        name = "account-service",
        url = "${account.service.url}"
)
public interface AccountFeignClient {

    @GetMapping("/number/{accountNumber}")
    AccountDto getByAccountNumber(
            @PathVariable("accountNumber") String accountNumber,
            @RequestHeader("Authorization") String authorization
    );
    @GetMapping("/internal/get/{accountNumber}")
    AccountDto getByInternalAccountNumber(
            @PathVariable("accountNumber") String accountNumber,
            @RequestHeader("Authorization") String authorization
    );


    @PutMapping("/update/{uuid}")
    AccountDto updateSenderAccountBalance(
            @PathVariable("uuid") UUID uuid,
            @Valid @RequestBody AccountUpdateRequest request,
            @RequestHeader("Authorization") String authorization
    );
    @PutMapping("/internal/update/{uuid}")
    AccountDto updateReceiverAccountBalance(
            @PathVariable("uuid") UUID uuid,
            @Valid @RequestBody AccountUpdateRequest request,
            @RequestHeader("Authorization") String authorization
    );
}
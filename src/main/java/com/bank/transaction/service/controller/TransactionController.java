package com.bank.transaction.service.controller;

import com.bank.transaction.service.dto.request.TransferRequest;
import com.bank.transaction.service.dto.response.TransactionResponse;
import com.bank.transaction.service.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Transfer Money
    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse transfer(
            @Valid @RequestBody TransferRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        return transactionService.transfer(request, jwt);
    }

    // Get Transaction by ID
    @GetMapping("/{transactionId}")
    public TransactionResponse getTransaction(
            @PathVariable("transactionId") String transactionId,
            @AuthenticationPrincipal Jwt jwt) {

        return transactionService.getByTransactionId(transactionId, jwt);
    }

    // Get All Transactions
    @GetMapping
    public List<TransactionResponse> getAll(
            @AuthenticationPrincipal Jwt jwt) {

        return transactionService.getAll(jwt);
    }

    // Get Transactions by Account Number
    @GetMapping("/account/{accountNumber}")
    public List<TransactionResponse> getByAccount(
            @PathVariable("accountNumber") String accountNumber,
            @AuthenticationPrincipal Jwt jwt) {

        return transactionService.getByAccount(accountNumber, jwt);
    }
}
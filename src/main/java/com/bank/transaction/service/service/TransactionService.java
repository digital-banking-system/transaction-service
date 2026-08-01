package com.bank.transaction.service.service;

import com.bank.transaction.service.dto.request.TransferRequest;
import com.bank.transaction.service.dto.response.TransactionResponse;
import com.bank.transaction.service.entity.Transaction;
import com.bank.transaction.service.exception.AccountNotFoundException;
import com.bank.transaction.service.exception.InsufficientBalanceException;
import com.bank.transaction.service.exception.InvalidTransactionException;
import com.bank.transaction.service.exception.TransactionNotFoundException;
import com.bank.transaction.service.feign.client.AccountFeignClient;
import com.bank.transaction.service.feign.dto.AccountDto;
import com.bank.transaction.service.feign.dto.AccountUpdateRequest;
import com.bank.transaction.service.repository.TransactionRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountFeignClient accountFeignClient;

    public TransactionService(TransactionRepository transactionRepository,
                              AccountFeignClient accountFeignClient) {
        this.transactionRepository = transactionRepository;
        this.accountFeignClient = accountFeignClient;
    }

    @Transactional
    public TransactionResponse transfer(TransferRequest request, Jwt jwt) {

        String authorization = "Bearer " + jwt.getTokenValue();

        validateBasic(request);

        AccountDto sender = fetchSenderAccountOrThrow(request.getFromAccountNumber(), authorization);
        AccountDto receiver = fetchReceiverAccountOrThrow(request.getToAccountNumber(), authorization);

        validateBusiness(sender, receiver, request.getAmount());

        // Debit Sender
        accountFeignClient.updateSenderAccountBalance(
                sender.getId(),
                new AccountUpdateRequest(sender.getBalance().subtract(request.getAmount())),
                authorization
        );

        // Credit Receiver
        accountFeignClient.updateReceiverAccountBalance(
                receiver.getId(),
                new AccountUpdateRequest(receiver.getBalance().add(request.getAmount())),
                authorization
        );

        Transaction transaction = new Transaction();
        transaction.setTransactionId(generateTransactionId());
        transaction.setReferenceNumber(generateReferenceNumber());
        transaction.setFromAccountNumber(sender.getAccountNumber());
        transaction.setToAccountNumber(receiver.getAccountNumber());
        transaction.setAmount(request.getAmount());
        transaction.setTransactionType("TRANSFER");
        transaction.setDescription(request.getDescription());
        transaction.setStatus("SUCCESS");

        Transaction saved = transactionRepository.save(transaction);

        return mapToResponse(saved);
    }

    public TransactionResponse getByTransactionId(String transactionId, Jwt jwt) {

        validateJwt(jwt);

        Transaction txn = transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() ->
                        new TransactionNotFoundException("Transaction not found"));

        return mapToResponse(txn);
    }

    public List<TransactionResponse> getAll(Jwt jwt) {

        validateJwt(jwt);

        return transactionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<TransactionResponse> getByAccount(String accountNumber, Jwt jwt) {

        String authorization = "Bearer " + jwt.getTokenValue();

        validateJwt(jwt);

        // Verify account exists using INTERNAL API
        fetchReceiverAccountOrThrow(accountNumber, authorization);

        List<TransactionResponse> result = new ArrayList<>();

        result.addAll(
                transactionRepository.findByFromAccountNumber(accountNumber)
                        .stream()
                        .map(this::mapToResponse)
                        .toList()
        );

        result.addAll(
                transactionRepository.findByToAccountNumber(accountNumber)
                        .stream()
                        .map(this::mapToResponse)
                        .toList()
        );

        return result;
    }

    // --------------------------------------------------------

    private void validateJwt(Jwt jwt) {

        if (jwt == null) {
            throw new InvalidTransactionException("Invalid Token");
        }
    }

    private void validateBasic(TransferRequest request) {

        if (request.getFromAccountNumber().equals(request.getToAccountNumber())) {
            throw new InvalidTransactionException("Sender and Receiver cannot be same.");
        }

        if (request.getAmount() == null ||
                request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Invalid Amount.");
        }
    }

    private void validateBusiness(AccountDto sender,
                                  AccountDto receiver,
                                  BigDecimal amount) {

        if (!"ACTIVE".equalsIgnoreCase(sender.getStatus())) {
            throw new InvalidTransactionException("Sender Account is Inactive");
        }

        if (!"ACTIVE".equalsIgnoreCase(receiver.getStatus())) {
            throw new InvalidTransactionException("Receiver Account is Inactive");
        }

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient Balance");
        }
    }

    private AccountDto fetchSenderAccountOrThrow(String accountNumber,
                                           String authorization) {

        try {

            AccountDto dto = accountFeignClient.getByAccountNumber(
                    accountNumber,
                    authorization
            );

            if (dto == null) {
                throw new AccountNotFoundException("Account Not Found");
            }

            return dto;

        } catch (Exception ex) {
            throw new AccountNotFoundException("Account Not Found");
        }
    }
    private AccountDto fetchReceiverAccountOrThrow(String accountNumber,
                                                 String authorization) {

        try {

            AccountDto dto = accountFeignClient.getByInternalAccountNumber(
                    accountNumber,
                    authorization
            );

            if (dto == null) {
                throw new AccountNotFoundException("Account Not Found");
            }

            return dto;

        } catch (Exception ex) {
            throw new AccountNotFoundException("Account Not Found");
        }
    }


    private TransactionResponse mapToResponse(Transaction txn) {

        TransactionResponse response = new TransactionResponse();

        response.setId(txn.getId());
        response.setTransactionId(txn.getTransactionId());
        response.setReferenceNumber(txn.getReferenceNumber());
        response.setFromAccountNumber(txn.getFromAccountNumber());
        response.setToAccountNumber(txn.getToAccountNumber());
        response.setAmount(txn.getAmount());
        response.setTransactionType(txn.getTransactionType());
        response.setDescription(txn.getDescription());
        response.setStatus(txn.getStatus());
        response.setCreatedAt(txn.getCreatedAt());

        return response;
    }

    private String generateTransactionId() {
        return "TXN" + Math.abs(UUID.randomUUID().hashCode());
    }

    private String generateReferenceNumber() {
        return "REF" + Math.abs(UUID.randomUUID().hashCode());
    }
}
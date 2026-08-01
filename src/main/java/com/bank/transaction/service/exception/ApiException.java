package com.bank.transaction.service.exception;

public class ApiException extends RuntimeException{
    public ApiException(String message) {
        super(message);
    }
}

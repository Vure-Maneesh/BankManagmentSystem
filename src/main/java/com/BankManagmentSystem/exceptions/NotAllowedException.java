package com.BankManagmentSystem.exceptions;

import org.springframework.http.HttpStatus;

public class NotAllowedException extends CustomException {

    public NotAllowedException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }

}
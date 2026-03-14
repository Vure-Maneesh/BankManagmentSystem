package com.BankManagmentSystem.exceptions;

import org.springframework.http.HttpStatus;

public class BankAlreadyExists extends CustomException {
    public BankAlreadyExists(String msg) {
        super(msg, HttpStatus.CONFLICT);
    }

}

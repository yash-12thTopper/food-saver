package com.foodsaver.foodsaver_backend.exception;

public class DuplicatePhoneException extends RuntimeException {

    public DuplicatePhoneException(String phone) {
        super("Phone number is already registered: " + phone);
    }
}

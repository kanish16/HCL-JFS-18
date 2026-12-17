package com.bloodbank.bloodbankdonormanagementsystem.exception;
/**
 * API quality: exceptions are translated centrally into stable RFC 7807 error responses.
 */

public class BloodBankException extends RuntimeException {
    public BloodBankException(String message) {
        super(message);
    }

    public BloodBankException(String message, Throwable cause) {
        super(message, cause);
    }
}
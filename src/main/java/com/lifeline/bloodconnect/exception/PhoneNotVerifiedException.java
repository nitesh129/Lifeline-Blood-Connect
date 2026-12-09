package com.lifeline.bloodconnect.exception;

public class PhoneNotVerifiedException extends RuntimeException {
    public PhoneNotVerifiedException() {
        super("Phone number not verified. Please verify the OTP sent to your phone.");
    }
}
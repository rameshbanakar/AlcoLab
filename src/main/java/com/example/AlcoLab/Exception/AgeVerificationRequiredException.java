package com.example.AlcoLab.Exception;

public class AgeVerificationRequiredException extends RuntimeException {
    public AgeVerificationRequiredException(String message) {
        super(message);
    }
}

package com.blooddonor.exception;

/** Thrown when a donor tries to respond to a request they cannot fulfil. */
public class NotEligibleException extends RuntimeException {
    public NotEligibleException(String message) { super(message); }
}

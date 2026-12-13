package com.blooddonor.exception;

/** Thrown when an id in the URL does not exist (or is not yours to see). */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) { super(message); }
}

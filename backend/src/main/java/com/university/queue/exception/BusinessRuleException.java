package com.university.queue.exception;

/** A request that is valid in shape but breaks a queue or data rule (HTTP 409). */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}

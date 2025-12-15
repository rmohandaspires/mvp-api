package com.mvp.api.application.email;

public class EmailSendingException extends Exception {
    
    public EmailSendingException(String message, Throwable cause) {
        super(message, cause);
    }
}
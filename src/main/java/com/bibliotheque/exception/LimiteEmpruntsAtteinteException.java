package com.bibliotheque.exception;

public class LimiteEmpruntsAtteinteException extends RuntimeException {
    public LimiteEmpruntsAtteinteException(String message) {
        super(message);
    }
}

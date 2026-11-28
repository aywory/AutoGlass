package ru.dontu.autoglass.service;

import org.springframework.http.HttpStatus;

public class CatalogProblem extends RuntimeException {
    private final HttpStatus status;

    public CatalogProblem(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus status() { return status; }
}

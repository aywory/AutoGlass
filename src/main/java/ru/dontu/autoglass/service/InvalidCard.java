package ru.dontu.autoglass.service;

import java.util.Map;

public class InvalidCard extends RuntimeException {
    private final Map<String, String> errors;

    public InvalidCard(Map<String, String> errors) {
        super("Проверьте данные карточки.");
        this.errors = Map.copyOf(errors);
    }

    public Map<String, String> errors() { return errors; }
}

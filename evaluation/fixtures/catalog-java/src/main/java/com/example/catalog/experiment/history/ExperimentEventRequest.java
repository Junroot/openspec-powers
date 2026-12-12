package com.example.catalog.experiment.history;

public record ExperimentEventRequest(String title, int rating, String label, String locale, int attempts) {
}

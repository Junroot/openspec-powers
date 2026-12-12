package com.example.catalog.common.web;

public class NotFoundException extends RuntimeException {

    public NotFoundException(String entity, long id) {
        super(entity + " " + id + " not found");
    }
}

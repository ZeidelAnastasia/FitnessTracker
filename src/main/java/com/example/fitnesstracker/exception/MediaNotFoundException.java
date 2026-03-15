package com.example.fitnesstracker.exception;

public class MediaNotFoundException extends RuntimeException {
    public MediaNotFoundException(Long id) {
        super("Media not found with id: " + id);
    }
}

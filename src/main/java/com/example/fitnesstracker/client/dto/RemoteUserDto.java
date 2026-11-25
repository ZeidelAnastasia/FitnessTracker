package com.example.fitnesstracker.client.dto;

public record RemoteUserDto(
        Long id,
        String username,
        String email
) {
}
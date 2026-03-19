package com.example.fitnesstracker.dto;

import com.example.fitnesstracker.entity.RefreshToken;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class AuthResponseDTO {
    private String accessToken;
    private String refreshToken;
}

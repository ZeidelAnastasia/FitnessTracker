package com.example.fitnesstracker.service;

import com.example.fitnesstracker.client.UserServiceClient;
import com.example.fitnesstracker.client.dto.RemoteUserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RemoteUserService {

    private final UserServiceClient userServiceClient;

    public RemoteUserDto getUser(Long userId) {
        return userServiceClient.getUserById(userId);
    }
}
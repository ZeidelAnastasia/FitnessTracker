package com.example.fitnesstracker.client;

import com.example.fitnesstracker.client.dto.RemoteUserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "user-service",
        url = "${fitness.services.user.url}"
)
public interface UserServiceClient {

    @GetMapping("/api/users/{userId}")
    RemoteUserDto getUserById(@PathVariable("userId") Long userId);
}
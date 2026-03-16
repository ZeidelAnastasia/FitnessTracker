package com.example.fitnesstracker.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void workoutsEndpointNotAuthenticated() throws Exception {

        mockMvc.perform(get("/workouts")).andExpect(status().isForbidden());
    }

    @Test
    void mediaEndpointNotAuthenticated() throws Exception {

        mockMvc.perform(get("/media/1")).andExpect(status().isForbidden());
    }

    @Test
    void authEndpointsAccessibleWithoutAuth() throws Exception {

        mockMvc.perform(get("/auth/login")).andExpect(status().is5xxServerError());
    }
}

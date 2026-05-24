package com.winwin.authapi.controller;

import com.winwin.authapi.config.SecurityConfig;
import com.winwin.authapi.dto.ProcessRequest;
import com.winwin.authapi.filter.JwtAuthFilter;
import com.winwin.authapi.security.UserDetailsServiceImpl;
import com.winwin.authapi.service.JwtService;
import com.winwin.authapi.service.ProcessService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({ProcessController.class})
@Import({SecurityConfig.class, JwtAuthFilter.class})
@TestPropertySource(properties = {
        "app.jwt.secret=bA7nnBF6dZhCFjqa7RKAnBPP5abVYww8",
        "app.jwt.expiration=3600000"
})
class ProcessControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProcessService processService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void process_withoutToken_shouldReturn401() throws Exception {
        mockMvc.perform(post("/api/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProcessRequest("hello"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void process_withInvalidToken_shouldReturn401() throws Exception {
        when(jwtService.isValid("bad-token")).thenReturn(false);

        mockMvc.perform(post("/api/process")
                        .header("Authorization", "Bearer bad-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProcessRequest("hello"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void process_withValidAuth_shouldReturn200() throws Exception {
        UUID userId = UUID.randomUUID();
        when(processService.process(any(UUID.class), anyString())).thenReturn("OLLEH");

        var auth = new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());

        mockMvc.perform(post("/api/process")
                        .with(authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProcessRequest("hello"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("OLLEH"));
    }
}

package com.winwin.dataapi;

import com.winwin.dataapi.controller.TransformController;
import com.winwin.dataapi.dto.TransformRequest;
import com.winwin.dataapi.service.TransformService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransformController.class)
@TestPropertySource(properties = "app.internal-token=test-token")
class TransformControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TransformService transformService;

    @Test
    void transform_withValidToken_shouldReturn200() throws Exception {
        when(transformService.transform("hello")).thenReturn("OLLEH");

        mockMvc.perform(post("/api/transform")
                        .header("X-Internal-Token", "test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TransformRequest("hello"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("OLLEH"));
    }

    @Test
    void transform_withInvalidToken_shouldReturn403() throws Exception {
        mockMvc.perform(post("/api/transform")
                        .header("X-Internal-Token", "invalid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TransformRequest("hello"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void transform_withBlankText_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/transform")
                        .header("X-Internal-Token", "test-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"\"}"))
                .andExpect(status().isBadRequest());
    }
}

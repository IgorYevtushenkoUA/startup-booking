package com.winwin.authapi.controller;

import com.winwin.authapi.dto.ProcessRequest;
import com.winwin.authapi.dto.ProcessResponse;
import com.winwin.authapi.service.ProcessService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ProcessController {

    private final ProcessService processService;

    public ProcessController(ProcessService processService) {
        this.processService = processService;
    }

    @PostMapping("/process")
    public ResponseEntity<ProcessResponse> process(@Valid @RequestBody ProcessRequest request, Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        String result = processService.process(userId, request.text());
        return ResponseEntity.ok(new ProcessResponse(result));
    }
}

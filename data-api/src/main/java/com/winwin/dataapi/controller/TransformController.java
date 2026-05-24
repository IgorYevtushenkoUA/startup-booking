package com.winwin.dataapi.controller;

import com.winwin.dataapi.dto.TransformRequest;
import com.winwin.dataapi.dto.TransformResponse;
import com.winwin.dataapi.service.TransformService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api")
public class TransformController {

    private final TransformService transformService;

    public TransformController(TransformService transformService) {
        this.transformService = transformService;
    }

    @PostMapping("/transform")
    public ResponseEntity<TransformResponse> transform(@Valid @RequestBody TransformRequest request){
        log.info("Transform request: {}", request.text());
        String result = transformService.transform(request.text());
        return ResponseEntity.ok(new TransformResponse(result));
    }

}

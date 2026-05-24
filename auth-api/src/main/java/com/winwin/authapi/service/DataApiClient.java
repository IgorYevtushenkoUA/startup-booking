package com.winwin.authapi.service;

import com.winwin.authapi.dto.TransformRequest;
import com.winwin.authapi.dto.TransformResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
public class DataApiClient {

    private final RestClient restClient;
    private final String internalToken;

    public DataApiClient(RestClient restClient,
                         @Value("${app.internal-token}") String internalToken) {
        this.restClient = restClient;
        this.internalToken = internalToken;
    }

    public TransformResponse transform(String text) {
        TransformResponse response = restClient.post()
                .uri("/api/transform")
                .header("X-Internal-Token", internalToken)
                .body(new TransformRequest(text))
                .retrieve()
                .onStatus(status -> !status.is2xxSuccessful(), (req, res) -> {
                    throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "data-api call failed");
                })
                .body(TransformResponse.class);

        if (response == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Empty response from data-api");
        }

        return response;
    }
}

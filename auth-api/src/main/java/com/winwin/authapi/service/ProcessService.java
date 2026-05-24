package com.winwin.authapi.service;

import com.winwin.authapi.dto.TransformResponse;
import com.winwin.authapi.entity.ProcessingLog;
import com.winwin.authapi.repository.ProcessingLogRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ProcessService {

    private final DataApiClient dataApiClient;
    private final ProcessingLogRepository logRepository;

    public ProcessService(DataApiClient dataApiClient,
                          ProcessingLogRepository logRepository) {
        this.dataApiClient = dataApiClient;
        this.logRepository = logRepository;
    }

    public String process(UUID userId, String input) {
        TransformResponse response = dataApiClient.transform(input);

        ProcessingLog log = new ProcessingLog();
        log.setUserId(userId);
        log.setInputText(input);
        log.setOutputText(response.result());
        logRepository.save(log);

        return response.result();
    }

}

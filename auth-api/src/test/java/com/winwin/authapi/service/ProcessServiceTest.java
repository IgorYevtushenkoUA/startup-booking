package com.winwin.authapi.service;

import com.winwin.authapi.dto.TransformResponse;
import com.winwin.authapi.repository.ProcessingLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcessServiceTest {

    @Mock
    private DataApiClient dataApiClient;

    @Mock
    private ProcessingLogRepository logRepository;

    @InjectMocks
    private ProcessService processService;

    @Test
    void process_shouldReturnTransformedResult() {
        UUID userId = UUID.randomUUID();
        when(dataApiClient.transform("hello")).thenReturn(new TransformResponse("OLLEH"));

        String result = processService.process(userId, "hello");

        assertThat(result).isEqualTo("OLLEH");
    }

    @Test
    void process_shouldSaveLogToDB() {
        UUID userId = UUID.randomUUID();
        when(dataApiClient.transform("hello")).thenReturn(new TransformResponse("OLLEH"));

        processService.process(userId, "hello");

        verify(logRepository).save(argThat(log ->
                log.getUserId().equals(userId) &&
                        log.getInputText().equals("hello") &&
                        log.getOutputText().equals("OLLEH")
        ));
    }

    @Test
    void process_whenDataApiThrows_shouldNotSaveLog() {
        UUID userId = UUID.randomUUID();
        when(dataApiClient.transform(anyString()))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_GATEWAY));

        assertThatThrownBy(() -> processService.process(userId, "hello"))
                .isInstanceOf(ResponseStatusException.class);

        verify(logRepository, never()).save(any());
    }
}
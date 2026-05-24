package com.winwin.dataapi;

import com.winwin.dataapi.service.TransformService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class TransformServiceTest {

    private TransformService transformService;

    @BeforeEach
    void setUp() {
        transformService = new TransformService();
    }

    @Test
    void transform_shouldReverseAndUppercase(){
        String result = transformService.transform("hello");
        assertThat(result).isEqualTo("OLLEH");
    }

    @Test
    void transform_shouldHandleMultipleWords() {
        String result = transformService.transform("hello world");
        assertThat(result).isEqualTo("DLROW OLLEH");
    }

    @Test
    void transform_shouldHandleSingleChar() {
        String result = transformService.transform("a");
        assertThat(result).isEqualTo("A");
    }

}

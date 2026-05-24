package com.winwin.dataapi.dto;

import jakarta.validation.constraints.NotBlank;

public record TransformRequest(
        @NotBlank(message = "text mustn`t be blank")
        String text
) {
}

package com.winwin.authapi.dto;

import jakarta.validation.constraints.NotBlank;

public record ProcessRequest(@NotBlank(message = "text must not be blank") String text) {
}

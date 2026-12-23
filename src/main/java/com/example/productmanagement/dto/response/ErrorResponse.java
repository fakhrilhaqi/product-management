package com.example.productmanagement.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.Map;

@Getter
@Builder
public class ErrorResponse {
    private boolean success;
    private String message;
    private Map<String,String> errors;
    private Instant timestamp;
}

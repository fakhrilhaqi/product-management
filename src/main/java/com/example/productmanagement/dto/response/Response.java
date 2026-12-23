package com.example.productmanagement.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
public class Response<T> {
    private final boolean success;
    private final String message;
    private final T data;
    private final Instant timestamp;
}

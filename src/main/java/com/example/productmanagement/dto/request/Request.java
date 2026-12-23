package com.example.productmanagement.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class Request {
    @NotBlank
    @Size(max = 100)
    private String name;

    @Size(max = 1000)
    private String description;

    @NotNull
    @Positive
    @Digits(integer = 12, fraction = 2)
    @DecimalMin("0.01")
    private BigDecimal price;
}

package com.example.productmanagement.dto.response;

import java.math.BigDecimal;
import java.util.Date;

public record ProductResponse(int id,
                              String name,
                              String description,
                              BigDecimal price,
                              Date createdAt) {
}

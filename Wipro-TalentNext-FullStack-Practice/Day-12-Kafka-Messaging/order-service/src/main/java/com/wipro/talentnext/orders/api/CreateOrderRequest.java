package com.wipro.talentnext.orders.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Details needed to create an order.")
public record CreateOrderRequest(
        @NotBlank
        @Size(max = 100)
        @Schema(example = "Avery Johnson")
        String customerName,

        @NotBlank
        @Size(max = 150)
        @Schema(example = "Wireless Headphones")
        String productName,

        @Positive
        @Schema(example = "2")
        int quantity,

        @DecimalMin(value = "0.01")
        @Digits(integer = 10, fraction = 2)
        @Schema(example = "79.95")
        BigDecimal price
) {
}

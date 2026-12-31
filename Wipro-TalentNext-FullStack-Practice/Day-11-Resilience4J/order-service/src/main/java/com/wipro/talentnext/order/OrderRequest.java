package com.wipro.talentnext.order;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderRequest(
        @NotNull @Positive Long productId,
        @NotNull @Positive Integer quantity) {
}

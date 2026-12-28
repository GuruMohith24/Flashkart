package com.mohith.flashkart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderRequest(@NotNull Long productId,@NotBlank String userId, @NotNull @Positive Integer quantity) {
    
}

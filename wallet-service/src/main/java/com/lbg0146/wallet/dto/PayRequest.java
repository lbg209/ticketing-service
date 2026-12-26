package com.lbg0146.wallet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record PayRequest(@Positive long amount, @NotBlank String idempotencyKey) {
}
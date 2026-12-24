package com.lbg0146.wallet.dto;

import jakarta.validation.constraints.NotNull;

public record WalletCreateRequest(@NotNull Long userId) {
}
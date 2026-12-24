package com.lbg0146.wallet.dto;

import com.lbg0146.wallet.entity.Wallet;

public record WalletResponse(Long userId, long balance) {
    public static WalletResponse from(Wallet wallet) {
        return new WalletResponse(wallet.getUserId(), wallet.getBalance());
    }
}

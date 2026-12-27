package com.lbg0146.ticket.global.client.dto;

public record WalletPayRequest(long amount, String idempotencyKey) {
}
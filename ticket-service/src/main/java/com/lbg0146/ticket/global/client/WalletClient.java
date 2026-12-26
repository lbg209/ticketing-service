package com.lbg0146.ticket.global.client;

import com.lbg0146.ticket.global.client.dto.WalletPayRequest;
import com.lbg0146.ticket.global.client.dto.WalletPayResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class WalletClient {

    private final RestClient restClient;

    public WalletClient(@Value("${wallet.url}") String walletUrl) {
        this.restClient = RestClient.builder()
                                    .baseUrl(walletUrl)
                                    .build();
    }

    public WalletPayResponse pay(Long userId, long amount) {
        return restClient.post()
                .uri("/api/wallets/{userId}/pay", userId)
                .body(new WalletPayRequest(amount))
                .retrieve()
                .body(WalletPayResponse.class);
    }
}

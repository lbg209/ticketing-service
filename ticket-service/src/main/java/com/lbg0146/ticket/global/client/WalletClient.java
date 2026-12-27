package com.lbg0146.ticket.global.client;

import com.lbg0146.ticket.global.client.dto.WalletErrorResponse;
import com.lbg0146.ticket.global.client.dto.WalletPayRequest;
import com.lbg0146.ticket.global.client.dto.WalletPayResponse;
import com.lbg0146.ticket.global.exception.BusinessException;
import com.lbg0146.ticket.global.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

@Component
@Slf4j
public class WalletClient {

    private final RestClient restClient;
    private static final int MAX_ATTEMPTS = 2;

    public WalletClient(@Value("${wallet.url}") String walletUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(1));
        factory.setReadTimeout(Duration.ofSeconds(3));

        this.restClient = RestClient.builder()
                .baseUrl(walletUrl)
                .requestFactory(factory)
                .build();
    }

    public WalletPayResponse pay(Long userId, long amount, String idempotencyKey) {

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return requestPay(userId, amount, idempotencyKey);
            } catch (HttpClientErrorException e) {
                throw toBusinessException(e);
            } catch (RestClientException e) {
                log.warn("결제 응답 없음, 시도 {}/{}", attempt, MAX_ATTEMPTS);
            }
        }
        throw new BusinessException(ErrorCode.WALLET_UNAVAILABLE);
    }

    private WalletPayResponse requestPay(Long userId, long amount, String idempotencyKey) {
        return restClient.post()
                .uri("/api/wallets/{userId}/pay", userId)
                .body(new WalletPayRequest(amount, idempotencyKey))
                .retrieve()
                .body(WalletPayResponse.class);
    }

    private BusinessException toBusinessException(HttpClientErrorException e) {
        WalletErrorResponse error = e.getResponseBodyAs(WalletErrorResponse.class);

        String code = error == null ? null : error.code();

        if ("INSUFFICIENT_BALANCE".equals(code)) {
            return new BusinessException(ErrorCode.INSUFFICIENT_BALANCE);
        }
        if ("WALLET_NOT_FOUND".equals(code)) {
            return new BusinessException(ErrorCode.WALLET_NOT_FOUND);
        }
        return new BusinessException(ErrorCode.WALLET_UNAVAILABLE);

    }

    public void refund(String paymentId) {
        try {
            restClient.post()
                    .uri("/api/payments/{paymentId}/refund", paymentId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.error("환불 실패, 직접 확인 필요. paymentId={}", paymentId, e);
        }
    }
}

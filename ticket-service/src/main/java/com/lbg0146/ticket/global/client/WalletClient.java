package com.lbg0146.ticket.global.client;

import com.lbg0146.ticket.global.client.dto.WalletErrorResponse;
import com.lbg0146.ticket.global.client.dto.WalletPayRequest;
import com.lbg0146.ticket.global.client.dto.WalletPayResponse;
import com.lbg0146.ticket.global.exception.BusinessException;
import com.lbg0146.ticket.global.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

@Component
public class WalletClient {

    private final RestClient restClient;

    public WalletClient(@Value("${wallet.url}") String walletUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(1));
        factory.setReadTimeout(Duration.ofSeconds(3));

        this.restClient = RestClient.builder()
                                    .baseUrl(walletUrl)
                                    .requestFactory(factory)
                                    .build();
    }

    public WalletPayResponse pay(Long userId, long amount) {

        try {
            return restClient.post()
                    .uri("/api/wallets/{userId}/pay", userId)
                    .body(new WalletPayRequest(amount))
                    .retrieve()
                    .body(WalletPayResponse.class);
        } catch (HttpClientErrorException e) {
            throw toBusinessException(e);
        } catch (RestClientException e) {
            throw new BusinessException(ErrorCode.WALLET_UNAVAILABLE);
        }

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
}

package com.lbg0146.wallet.listener;

import com.lbg0146.wallet.service.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RefundListener {

    private final WalletService walletService;

    @KafkaListener(topics = "refund")
    public void onRefund(String paymentId) {
        log.info("환불 요청 받음. paymentId={}", paymentId);
        walletService.refund(paymentId);
    }

}

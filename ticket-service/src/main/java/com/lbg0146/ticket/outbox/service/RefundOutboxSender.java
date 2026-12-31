package com.lbg0146.ticket.outbox.service;

import com.lbg0146.ticket.outbox.entity.RefundOutbox;
import com.lbg0146.ticket.outbox.repository.RefundOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "outbox.enabled", havingValue = "true", matchIfMissing = true)
public class RefundOutboxSender {

    private final RefundOutboxRepository refundOutboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay = 1000)
    public void send() {
        for (RefundOutbox outbox : refundOutboxRepository.findBySentFalseOrderById()) {
            kafkaTemplate.send("refund", outbox.getPaymentId()).join();

            outbox.markSent();
            refundOutboxRepository.save(outbox); // 하나 보내면 바로 저장
            log.info("환불 메시지 보냄. paymentId={}", outbox.getPaymentId());
        }
    }
}

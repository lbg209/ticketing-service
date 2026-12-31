package com.lbg0146.ticket.outbox.service;

import com.lbg0146.ticket.outbox.entity.RefundOutbox;
import com.lbg0146.ticket.outbox.repository.RefundOutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefundOutboxService {

    private final RefundOutboxRepository refundOutboxRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void save(String paymentId) {
        refundOutboxRepository.save(RefundOutbox.of(paymentId));
    }
}

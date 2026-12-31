package com.lbg0146.ticket.outbox.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefundOutbox {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String paymentId;

    @Column(nullable = false)
    private boolean sent;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public static RefundOutbox of(String paymentId) {
        RefundOutbox refundOutbox = new RefundOutbox();
        refundOutbox.paymentId = paymentId;
        refundOutbox.sent = false;
        refundOutbox.createdAt = LocalDateTime.now();

        return refundOutbox;
    }

    public void markSent() {
        this.sent = true;
    }
}

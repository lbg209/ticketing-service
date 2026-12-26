package com.lbg0146.wallet.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String paymentId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private long amount;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(unique = true, nullable = false)
    private String idempotencyKey;

    public static Payment of(Long userId, long amount, String idempotencyKey) {
        Payment payment = new Payment();
        payment.paymentId = UUID.randomUUID().toString();
        payment.userId = userId;
        payment.amount = amount;
        payment.createdAt = LocalDateTime.now();
        payment.idempotencyKey = idempotencyKey;

        return payment;
    }
}

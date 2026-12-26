package com.lbg0146.wallet.repository;

import com.lbg0146.wallet.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}

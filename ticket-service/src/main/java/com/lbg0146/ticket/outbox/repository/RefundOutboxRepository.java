package com.lbg0146.ticket.outbox.repository;

import com.lbg0146.ticket.outbox.entity.RefundOutbox;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefundOutboxRepository extends JpaRepository<RefundOutbox, Long> {

    List<RefundOutbox> findBySentFalseOrderById();
}

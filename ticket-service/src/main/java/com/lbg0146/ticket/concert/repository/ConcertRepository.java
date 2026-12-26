package com.lbg0146.ticket.concert.repository;

import com.lbg0146.ticket.concert.entity.Concert;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConcertRepository extends JpaRepository<Concert, Long> {
}

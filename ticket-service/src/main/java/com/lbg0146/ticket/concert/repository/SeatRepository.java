package com.lbg0146.ticket.concert.repository;

import com.lbg0146.ticket.concert.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByScheduleIdOrderById(Long scheduleId);
}

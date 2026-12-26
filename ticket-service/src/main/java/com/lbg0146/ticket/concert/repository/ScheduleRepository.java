package com.lbg0146.ticket.concert.repository;

import com.lbg0146.ticket.concert.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
}

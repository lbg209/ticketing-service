package com.lbg0146.ticket.reservation.repository;

import com.lbg0146.ticket.reservation.entity.Reservation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @EntityGraph(attributePaths = "seat")
    List<Reservation> findByUserIdOrderByIdDesc(Long userId);
}

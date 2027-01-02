package com.lbg0146.ticket.reservation.controller;

import com.lbg0146.ticket.reservation.dto.ReservationRequest;
import com.lbg0146.ticket.reservation.dto.ReservationResponse;
import com.lbg0146.ticket.reservation.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationResponse> reserve(@Valid @RequestBody ReservationRequest request) {
        ReservationResponse response = reservationService.reserve(request.userId(), request.seatId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ReservationResponse>> getReservations(@RequestParam Long userId) {
        return ResponseEntity.ok(reservationService.getReservations(userId));
    }

    @PostMapping("/{reservationId}/cancel")
    public ResponseEntity<ReservationResponse> cancel(@PathVariable Long reservationId,
                                                      @RequestParam Long userId) {
        return ResponseEntity.ok(reservationService.cancel(userId, reservationId));
    }
}

package com.lbg0146.ticket.concert.controller;

import com.lbg0146.ticket.concert.dto.SeatResponse;
import com.lbg0146.ticket.concert.service.SeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/schedules")
public class SeatController {

    private final SeatService seatService;

    @GetMapping("/{scheduleId}/seats")
    public ResponseEntity<List<SeatResponse>> getSeats(@PathVariable Long scheduleId) {
        return ResponseEntity.ok(seatService.getSeats(scheduleId));
    }
}

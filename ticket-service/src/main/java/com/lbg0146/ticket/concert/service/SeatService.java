package com.lbg0146.ticket.concert.service;

import com.lbg0146.ticket.concert.dto.SeatResponse;
import com.lbg0146.ticket.concert.entity.Seat;
import com.lbg0146.ticket.concert.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SeatService {

    private final SeatRepository seatRepository;

    public List<SeatResponse> getSeats(Long scheduleId) {
        List<Seat> seats = seatRepository.findByScheduleIdOrderById(scheduleId);

        List<SeatResponse> list = seats.stream()
                .map(seat -> SeatResponse.from(seat))
                .toList();

        return list;
    }
}

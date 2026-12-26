package com.lbg0146.ticket.concert.dto;

import com.lbg0146.ticket.concert.entity.Seat;
import com.lbg0146.ticket.concert.entity.SeatStatus;

public record SeatResponse(Long seatId, String seatNumber, long price, SeatStatus status) {

    public static SeatResponse from(Seat seat) {
        return new SeatResponse(seat.getId(), seat.getSeatNumber(), seat.getPrice(), seat.getStatus());
    }

}

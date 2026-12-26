package com.lbg0146.ticket.reservation.dto;

import com.lbg0146.ticket.reservation.entity.ReservationStatus;
import com.lbg0146.ticket.reservation.entity.Reservation;

public record ReservationResponse(Long reservationId,
                                  String seatNumber,
                                  long price,
                                  String paymentId,
                                  ReservationStatus status) {
    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getSeat().getSeatNumber(),
                reservation.getPrice(),
                reservation.getPaymentId(),
                reservation.getStatus()
        );
    }
}

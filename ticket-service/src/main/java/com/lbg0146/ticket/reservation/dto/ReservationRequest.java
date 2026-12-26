package com.lbg0146.ticket.reservation.dto;

import jakarta.validation.constraints.NotNull;

public record ReservationRequest(
        @NotNull Long userId,
        @NotNull Long seatId
) {
}

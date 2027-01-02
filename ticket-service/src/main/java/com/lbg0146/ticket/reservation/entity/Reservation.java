package com.lbg0146.ticket.reservation.entity;

import com.lbg0146.ticket.concert.entity.Seat;
import com.lbg0146.ticket.global.exception.BusinessException;
import com.lbg0146.ticket.global.exception.ErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seat_id", nullable = false)
    private Seat seat;

    @Column(nullable = false)
    private Long userId;

    private String paymentId;

    @Column(nullable = false)
    private long price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private ReservationStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public static Reservation of(Seat seat, Long userId, String paymentId) {
        Reservation reservation = new Reservation();
        reservation.seat = seat;
        reservation.userId = userId;
        reservation.paymentId = paymentId;
        reservation.price = seat.getPrice();
        reservation.status = ReservationStatus.CONFIRMED;
        reservation.createdAt = LocalDateTime.now();

        return reservation;
    }

    public void cancel() {
        if (this.status == ReservationStatus.CANCELLED) {
            throw new BusinessException(ErrorCode.RESERVATION_ALREADY_CANCELLED);
        }

        this.status = ReservationStatus.CANCELLED;
    }

}

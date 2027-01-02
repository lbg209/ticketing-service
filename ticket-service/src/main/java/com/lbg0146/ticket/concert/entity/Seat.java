package com.lbg0146.ticket.concert.entity;

import com.lbg0146.ticket.global.exception.BusinessException;
import com.lbg0146.ticket.global.exception.ErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"schedule_id", "seat_number"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @Column(nullable = false)
    private String seatNumber;

    @Column(nullable = false)
    private long price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private SeatStatus status;

    public static Seat of(Schedule schedule, String seatNumber, long price) {
        Seat seat = new Seat();

        seat.schedule = schedule;
        seat.seatNumber = seatNumber;
        seat.price = price;
        seat.status = SeatStatus.AVAILABLE;

        return seat;
    }

    public void sell() {
        if (this.status == SeatStatus.SOLD) {
            throw new BusinessException(ErrorCode.SEAT_ALREADY_SOLD);
        }
        this.status = SeatStatus.SOLD;
    }

    public void release() {
        this.status = SeatStatus.AVAILABLE;
    }

}

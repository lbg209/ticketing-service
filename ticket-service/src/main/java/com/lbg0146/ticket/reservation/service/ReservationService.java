package com.lbg0146.ticket.reservation.service;

import com.lbg0146.ticket.global.client.WalletClient;
import com.lbg0146.ticket.global.client.dto.WalletPayResponse;
import com.lbg0146.ticket.concert.entity.Seat;
import com.lbg0146.ticket.concert.repository.SeatRepository;
import com.lbg0146.ticket.global.exception.BusinessException;
import com.lbg0146.ticket.global.exception.ErrorCode;
import com.lbg0146.ticket.outbox.entity.RefundOutbox;
import com.lbg0146.ticket.outbox.repository.RefundOutboxRepository;
import com.lbg0146.ticket.outbox.service.RefundOutboxService;
import com.lbg0146.ticket.reservation.dto.ReservationResponse;
import com.lbg0146.ticket.reservation.entity.Reservation;
import com.lbg0146.ticket.reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationService {

    private final SeatRepository seatRepository;
    private final ReservationRepository reservationRepository;
    private final WalletClient walletClient;
    private final RefundOutboxService refundOutboxService;
    private final RefundOutboxRepository refundOutboxRepository;

    @Transactional
    public ReservationResponse reserve(Long userId, Long seatId) {

        Seat seat = seatRepository.findByIdForUpdate(seatId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SEAT_NOT_FOUND));

        seat.sell();

        String idempotencyKey = UUID.randomUUID().toString();
        WalletPayResponse payment = walletClient.pay(userId, seat.getPrice(), idempotencyKey);

        try {
            Reservation reservation = Reservation.of(seat, userId, payment.paymentId());
            reservationRepository.saveAndFlush(reservation);
            // TODO: 좌석 sql도 catch로 잡기 위해 saveAndFlush
            return ReservationResponse.from(reservation);

        } catch (RuntimeException e) {
            refundOutboxService.save(payment.paymentId());
            throw e;    // 좌석도 롤백되게 다시 던지기
        }
    }

    public List<ReservationResponse> getReservations(Long userId) {
        List<Reservation> reservations = reservationRepository.findByUserIdOrderByIdDesc(userId);

        List<ReservationResponse> list = reservations.stream()
                .map(reservation -> ReservationResponse.from(reservation))
                .toList();

        return list;
    }

    @Transactional
    public ReservationResponse cancel(Long userId, Long reservationId) {

        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .filter(r -> r.getUserId().equals(userId))
                .orElseThrow(() -> new BusinessException(ErrorCode.RESERVATION_NOT_FOUND));

        reservation.cancel();
        reservation.getSeat().release();
        refundOutboxRepository.save(RefundOutbox.of(reservation.getPaymentId()));

        return ReservationResponse.from(reservation);
    }
}

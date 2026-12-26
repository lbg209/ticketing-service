package com.lbg0146.ticket.reservation.service;

import com.lbg0146.ticket.global.client.WalletClient;
import com.lbg0146.ticket.global.client.dto.WalletPayResponse;
import com.lbg0146.ticket.concert.entity.Seat;
import com.lbg0146.ticket.concert.repository.SeatRepository;
import com.lbg0146.ticket.global.exception.BusinessException;
import com.lbg0146.ticket.global.exception.ErrorCode;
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

    @Transactional
    public ReservationResponse reserve(Long userId, Long seatId) {

        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SEAT_NOT_FOUND));

        seat.sell();

        String idempotencyKey = UUID.randomUUID().toString();
        WalletPayResponse payment = walletClient.pay(userId, seat.getPrice(), idempotencyKey);

        Reservation reservation = Reservation.of(seat, userId, payment.paymentId());
        reservationRepository.save(reservation);
        // TODO: 결제 성공 후 예매 저장이 실패하면 돈만 빠짐

        return ReservationResponse.from(reservation);
    }

    public List<ReservationResponse> getReservations(Long userId) {
        List<Reservation> reservations = reservationRepository.findByUserIdOrderByIdDesc(userId);

        List<ReservationResponse> list = reservations.stream()
                .map(reservation -> ReservationResponse.from(reservation))
                .toList();

        return list;
    }
}

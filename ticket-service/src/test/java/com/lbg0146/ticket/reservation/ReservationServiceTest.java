package com.lbg0146.ticket.reservation;

import com.lbg0146.ticket.concert.entity.Concert;
import com.lbg0146.ticket.concert.entity.Schedule;
import com.lbg0146.ticket.concert.entity.Seat;
import com.lbg0146.ticket.concert.entity.SeatStatus;
import com.lbg0146.ticket.concert.repository.ConcertRepository;
import com.lbg0146.ticket.concert.repository.ScheduleRepository;
import com.lbg0146.ticket.concert.repository.SeatRepository;
import com.lbg0146.ticket.global.client.WalletClient;
import com.lbg0146.ticket.global.client.dto.WalletPayResponse;
import com.lbg0146.ticket.global.exception.BusinessException;
import com.lbg0146.ticket.global.exception.ErrorCode;
import com.lbg0146.ticket.outbox.repository.RefundOutboxRepository;
import com.lbg0146.ticket.reservation.entity.ReservationStatus;
import com.lbg0146.ticket.reservation.repository.ReservationRepository;
import com.lbg0146.ticket.reservation.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringBootTest
@ActiveProfiles("test")
public class ReservationServiceTest {

    @Autowired
    ReservationService reservationService;
    @Autowired
    ConcertRepository concertRepository;
    @Autowired
    ScheduleRepository scheduleRepository;
    @Autowired
    SeatRepository seatRepository;
    @Autowired
    RefundOutboxRepository refundOutboxRepository;
    @MockitoSpyBean
    ReservationRepository reservationRepository;

    @MockitoBean
    WalletClient walletClient;

    @Test
    void 잔액이_부족하면_좌석은_그대로고_예매도_없다() {
        // 준비: 좌석 하나, 잔액 부족으로 거절하는 가짜 wallet
        Long userId = System.currentTimeMillis();
        Long seatId = createSeat();
        given(walletClient.pay(anyLong(), anyLong(), anyString()))
                .willThrow(new BusinessException(ErrorCode.INSUFFICIENT_BALANCE));

        // 실행 + 확인: 예매하면 잔액 부족 예외가 난다
        assertThatThrownBy(() -> reservationService.reserve(userId, seatId))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INSUFFICIENT_BALANCE);

        // 확인: 좌석, 예매, 환불
        Seat seat = seatRepository.findById(seatId).orElseThrow();
        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(reservationService.getReservations(userId)).isEmpty();
        verify(walletClient, never()).refund(anyString());
    }

    private Long createSeat() {
        Concert concert = concertRepository.save(Concert.of("예매 테스트"));
        Schedule schedule = scheduleRepository.save(Schedule.of(concert, LocalDateTime.now()));
        return seatRepository.save(Seat.of(schedule, "A1", 3000)).getId();
    }

    @Test
    void 결제_후_저장이_실패하면_환불을_편지함에_남기고_좌석은_그대로다() {
        // 준비: 결제는 성공하지만, 예매 저장은 실패한다
        Long userId = System.currentTimeMillis();
        Long seatId = createSeat();
        String paymentId = UUID.randomUUID().toString();
        given(walletClient.pay(anyLong(), anyLong(), anyString()))
                .willReturn(new WalletPayResponse(paymentId, 0));
        willThrow(new DataIntegrityViolationException("저장 실패"))
                .given(reservationRepository).saveAndFlush(any());

        // 실행 + 확인: 예매하면 에러가 난다
        assertThatThrownBy(() -> reservationService.reserve(userId, seatId))
                .isInstanceOf(DataIntegrityViolationException.class);

        // 확인: 편지함에는 남고, 좌석과 예매는 원래대로
        assertThat(refundOutboxRepository.findBySentFalseOrderById())
                .extracting("paymentId")
                .contains(paymentId);

        Seat seat = seatRepository.findById(seatId).orElseThrow();
        assertThat(seat.getStatus()).isEqualTo(SeatStatus.AVAILABLE);
        assertThat(reservationService.getReservations(userId)).isEmpty();
    }

    @Test
    void 두_번_취소해도_환불은_한_번만_남는다() {
        // 준비: 예매 하나
        Long userId = System.currentTimeMillis();
        Long seatId = createSeat();
        String paymentId = UUID.randomUUID().toString();
        given(walletClient.pay(anyLong(), anyLong(), anyString()))
                .willReturn(new WalletPayResponse(paymentId, 0));
        Long reservationId = reservationService.reserve(userId, seatId).reservationId();

        // 실행: 첫 번째 취소는 성공, 두 번째는 거절
        reservationService.cancel(userId, reservationId);
        assertThatThrownBy(() -> reservationService.cancel(userId, reservationId))
                .extracting("errorCode")
                .isEqualTo(ErrorCode.RESERVATION_ALREADY_CANCELLED);

        // 확인: 예매는 취소, 좌석은 비었고, 편지함에는 하나만
        assertThat(reservationService.getReservations(userId).get(0).status())
                .isEqualTo(ReservationStatus.CANCELLED);
        assertThat(seatRepository.findById(seatId).orElseThrow().getStatus())
                .isEqualTo(SeatStatus.AVAILABLE);
        assertThat(refundOutboxRepository.findBySentFalseOrderById())
                .extracting("paymentId")
                .containsOnlyOnce(paymentId);
    }
}

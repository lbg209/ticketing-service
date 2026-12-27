package com.lbg0146.ticket.reservation;

import com.lbg0146.ticket.concert.entity.Concert;
import com.lbg0146.ticket.concert.entity.Schedule;
import com.lbg0146.ticket.concert.entity.Seat;
import com.lbg0146.ticket.concert.repository.ConcertRepository;
import com.lbg0146.ticket.concert.repository.ScheduleRepository;
import com.lbg0146.ticket.concert.repository.SeatRepository;
import com.lbg0146.ticket.global.client.WalletClient;
import com.lbg0146.ticket.global.client.dto.WalletPayResponse;
import com.lbg0146.ticket.reservation.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

@SpringBootTest
@ActiveProfiles("test")
public class ReservationConcurrencyTest {

    @Autowired
    ReservationService reservationService;
    @Autowired
    ConcertRepository concertRepository;
    @Autowired
    ScheduleRepository scheduleRepository;
    @Autowired
    SeatRepository seatRepository;

    @MockitoBean
    WalletClient walletClient;

    @Test
    void 동시에_10명_예매하면_1명만_성공() throws ExecutionException, InterruptedException {
        // 준비: 좌석 하나, 항상 성공하는 가짜 결제
        AtomicInteger payCount = new AtomicInteger();
        given(walletClient.pay(anyLong(), anyLong(), anyString())).willAnswer(call -> {
            payCount.incrementAndGet();
            return new WalletPayResponse("test-payment", 0);
        });


        Concert concert = concertRepository.save(Concert.of("동시성 테스트"));
        Schedule schedule = scheduleRepository.save(Schedule.of(concert, LocalDateTime.now()));
        Long seatId = seatRepository.save(Seat.of(schedule, "A1", 3000)).getId();

        // 실행: 10명이 동시에 예매
        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();

        for (long i = 1; i <= 10; i++) {
            long userId = i;
            futures.add(pool.submit(() -> {
                start.await();                 // 출발 신호 기다리기
                try {
                    reservationService.reserve(userId, seatId);
                    success.incrementAndGet();
                } catch (RuntimeException e) {
                    System.out.println("실패: " + e.getClass().getSimpleName());
                }
                return null;
            }));
        }

        start.countDown();                     // 출발!
        for (Future<?> future : futures) {
            future.get();                      // 모두 끝날 때까지 기다리기
        }
        pool.shutdown();

        // 확인
        System.out.println("성공: " + success.get() + ", 결제: " + payCount.get());
        assertThat(success.get()).isEqualTo(1);
        assertThat(payCount.get()).isEqualTo(1);
    }
}

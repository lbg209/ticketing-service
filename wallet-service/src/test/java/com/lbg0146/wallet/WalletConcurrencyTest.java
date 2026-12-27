package com.lbg0146.wallet;

import com.lbg0146.wallet.service.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class WalletConcurrencyTest {

    @Autowired
    WalletService walletService;

    @Test


    void 동시에_10번_결제하면_10번_모두_빠진다() throws Exception {
        // 준비: 10000원이 든 지갑
        Long userId = System.currentTimeMillis();   // 실행할 때마다 새 유저
        walletService.create(userId);
        walletService.charge(userId, 10000);

        // 실행: 1000원씩 동시에 10번 결제
        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            futures.add(pool.submit(() -> {
                start.await();
                try {
                    walletService.pay(userId, 1000, UUID.randomUUID().toString());
                    success.incrementAndGet();
                } catch (RuntimeException e) {
                    System.out.println("결제 거절: " + e.getClass().getSimpleName());
                }
                return null;
            }));
        }

        start.countDown();
        for (Future<?> future : futures) {
            future.get();
        }
        pool.shutdown();

        // 확인
        long balance = walletService.get(userId).balance();
        System.out.println("성공: " + success.get() + ", 잔액: " + balance);
        assertThat(success.get()).isEqualTo(10);
        assertThat(balance).isZero();
    }

    @Test
    void 같은_환불이_동시에_10번_와도_한번만_돌려준다() throws Exception {
        // 준비: 10000원 충전, 1000원 결제 → 잔액 9000
        Long userId = System.currentTimeMillis();
        walletService.create(userId);
        walletService.charge(userId, 10000);
        String paymentId = walletService.pay(userId, 1000, UUID.randomUUID().toString()).paymentId();

        // 실행: 같은 결제를 동시에 10번 환불
        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            futures.add(pool.submit(() -> {
                start.await();
                walletService.refund(paymentId);
                return null;
            }));
        }

        start.countDown();
        for (Future<?> future : futures) {
            future.get();
        }
        pool.shutdown();

        // 확인: 1000원만 돌아와서 10000
        long balance = walletService.get(userId).balance();
        System.out.println("환불 후 잔액: " + balance);
        assertThat(balance).isEqualTo(10000);
    }
}

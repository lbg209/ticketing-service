package com.lbg0146.ticket.global.init;

import com.lbg0146.ticket.concert.entity.Concert;
import com.lbg0146.ticket.concert.entity.Schedule;
import com.lbg0146.ticket.concert.entity.Seat;
import com.lbg0146.ticket.concert.repository.ConcertRepository;
import com.lbg0146.ticket.concert.repository.ScheduleRepository;
import com.lbg0146.ticket.concert.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Profile("!prod")
@RequiredArgsConstructor
public class TestDataRunner implements CommandLineRunner {

    private final ConcertRepository concertRepository;
    private final ScheduleRepository scheduleRepository;
    private final SeatRepository seatRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (concertRepository.count() > 0) {
            return;
        }

        Concert concert = concertRepository.save(Concert.of("콘서트 A"));

        Schedule schedule = scheduleRepository.save(
                Schedule.of(concert, LocalDateTime.of(2027, 1, 24, 19, 0)));

        seatRepository.saveAll(List.of(
                Seat.of(schedule, "A1", 3000),
                Seat.of(schedule, "A2", 3000),
                Seat.of(schedule, "A3", 50000)));
    }
}

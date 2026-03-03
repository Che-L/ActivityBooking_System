package com.project.activitybooking.service;

import com.project.activitybooking.entity.ActivityBooking;
import com.project.activitybooking.repository.ActivityBookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class BookingQueueConsumer {

    private static final String BOOKING_QUEUE_KEY = "booking_queue";

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ActivityBookingRepository bookingRepository;

    // 每 20ms 从队列取一个任务
    @Scheduled(fixedRate = 20)
    public void consumeQueue() {

        // 从左侧 pop（FIFO）
        String record = redisTemplate.opsForList().leftPop(BOOKING_QUEUE_KEY);
        if (record == null) return;  // 队列空，退出

        // 解析 "userId:activityId"
        String[] parts = record.split(":");
        Long userId = Long.valueOf(parts[0]);
        Long activityId = Long.valueOf(parts[1]);

        // 最终写入数据库
        ActivityBooking booking = new ActivityBooking();
        booking.setUserId(userId);
        booking.setActivityId(activityId);
        bookingRepository.save(booking);

        System.out.println("Write to DB: user=" + userId + ", activity=" + activityId);
    }
}
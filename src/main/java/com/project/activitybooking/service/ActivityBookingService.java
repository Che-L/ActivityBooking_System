package com.project.activitybooking.service;

import com.project.activitybooking.entity.Activity;
import com.project.activitybooking.entity.ActivityBooking;
import com.project.activitybooking.repository.ActivityBookingRepository;
import com.project.activitybooking.repository.ActivityRepository;
import com.project.activitybooking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import java.util.Arrays;

import java.util.List;
import java.util.Optional;

@Service
public class ActivityBookingService {

    @Autowired
    private ActivityBookingRepository bookingRepository;

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private UserRepository userRepository;

    private final String REDIS_KEY_PREFIX = "activity_slots:";

    private final String BOOKING_QUEUE_KEY = "booking_queue";//队列推送

    // 初始化 Redis 库存
    public void initRedis(Long activityId) {
        String stockKey = "activity_slots:" + activityId;
        String userKey = "activity_user:" + activityId;

        Activity activity = activityRepository.findById(activityId).orElseThrow(() -> new RuntimeException("Activity not found"));
        // 初始化库存
        redisTemplate.opsForValue().set(stockKey, String.valueOf(activity.getRemainingSlots()));

        // 初始化报名用户集合
        List<ActivityBooking> bookings = bookingRepository.findByActivityId(activityId);
        for (ActivityBooking b : bookings) {
            redisTemplate.opsForSet().add(userKey, String.valueOf(b.getUserId()));
        }
    }

    // 抢名额（基础版，用 Redis 原子减库存）
    public boolean book(Long userId, Long activityId) throws Exception {

        // 1. 防重复报名
        Optional<ActivityBooking> existing = bookingRepository.findByUserIdAndActivityId(userId, activityId);
        if (existing.isPresent()) {
            throw new RuntimeException("User already booked this activity");
        }

        // 2. Redis key
        String key = REDIS_KEY_PREFIX + activityId;

        // 3. 原子减库存
        Long stock = redisTemplate.opsForValue().decrement(key, 1);
        if (stock < 0) {
            // 库存不足，回滚
            redisTemplate.opsForValue().increment(key, 1);
            throw new RuntimeException("No slots remaining");
        }

        // 4. 写入报名记录
        ActivityBooking booking = new ActivityBooking();
        booking.setUserId(userId);
        booking.setActivityId(activityId);
        bookingRepository.save(booking);

        // 5. 可选：同步数据库剩余名额（异步或定时任务）
        Activity activity = activityRepository.findById(activityId).orElseThrow(() -> new Exception("Activity not found"));
        activity.setRemainingSlots(Math.toIntExact(stock));
        activityRepository.save(activity);

        return true;
    }

    public void initAllRedis() {
        List<Activity> activities = activityRepository.findAll();
        for (Activity activity : activities) {
            initRedis(activity.getId());
        }
    }

    public boolean bookLua(Long userId, Long activityId) throws Exception {

        // 1️⃣ 校验用户存在
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found"); // 直接返回，不执行 Lua
        }

        // 2️⃣ 校验活动存在（可选）
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new Exception("Activity not found"));

        // 3️⃣ Redis Lua 抢名额
        String stockKey = "activity_slots:" + activityId;
        String userKey  = "activity_user:" + activityId;

        DefaultRedisScript<Long> luaScript = new DefaultRedisScript<>();
        luaScript.setScriptText(
                "local stock = tonumber(redis.call('GET', KEYS[1]))\n" +
                        "if stock <= 0 then return 0 end\n" +
                        "if redis.call('SISMEMBER', KEYS[2], ARGV[1]) == 1 then return -1 end\n" +
                        "redis.call('DECR', KEYS[1])\n" +
                        "redis.call('SADD', KEYS[2], ARGV[1])\n" +
                        "return 1"
        );
        luaScript.setResultType(Long.class);

        Long result = redisTemplate.execute(luaScript, List.of(stockKey, userKey), userId.toString());

        if (result == null || result != 1) {
            if (result == 0) throw new RuntimeException("No slots remaining");
            if (result == -1) throw new RuntimeException("User already booked this activity");
            throw new RuntimeException("Booking failed");
        }

        String record = userId + ":" + activityId;
        redisTemplate.opsForList().rightPush(BOOKING_QUEUE_KEY, record);

        return true;
    }
}

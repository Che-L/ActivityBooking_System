package com.project.activitybooking.service;

import com.project.activitybooking.entity.Activity;
import com.project.activitybooking.repository.ActivityRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisService {

    private final StringRedisTemplate redisTemplate;
    private final ActivityRepository activityRepository;

    public RedisService(StringRedisTemplate redisTemplate, ActivityRepository activityRepository) {
        this.redisTemplate = redisTemplate;
        this.activityRepository = activityRepository;
    }

    /**
     * 将活动剩余名额写入 Redis
     * key: activity:stock:{activityId}
     */
    public void loadActivityStockToRedis(Long activityId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activity not found"));

        String key = "activity:stock:" + activityId;
        String stock = activity.getRemainingSlots().toString();

        redisTemplate.opsForValue().set(key, stock);

        System.out.println("Loaded activity stock to Redis: " + key + " = " + stock);
    }

    /**
     * 从 Redis 获取活动库存
     */
    public Integer getActivityStockFromRedis(Long activityId) {
        String key = "activity:stock:" + activityId;
        String stock = redisTemplate.opsForValue().get(key);
        if (stock == null) return null;
        return Integer.valueOf(stock);
    }

    /**
     * Redis 库存扣减（原子操作）
     * 返回剩余库存
     */
    public Long decrementStock(Long activityId) {
        String key = "activity:stock:" + activityId;
        // redisTemplate.opsForValue().decrement 返回 Long 类型
        return redisTemplate.opsForValue().decrement(key);
    }
}

package com.project.activitybooking.controller;

import com.project.activitybooking.service.RedisService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/redis")
public class RedisController {

    private final RedisService redisService;

    public RedisController(RedisService redisService) {
        this.redisService = redisService;
    }

    // 初始化库存
    @PostMapping("/loadStock/{activityId}")
    public String loadStock(@PathVariable Long activityId) {
        redisService.loadActivityStockToRedis(activityId);
        return "Stock loaded into Redis";
    }
}

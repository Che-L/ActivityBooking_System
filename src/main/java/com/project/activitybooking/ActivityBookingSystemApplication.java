package com.project.activitybooking;

import com.project.activitybooking.service.ActivityBookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling

public class ActivityBookingSystemApplication implements CommandLineRunner {

    @Autowired
    private ActivityBookingService bookingService;

    public static void main(String[] args) {
        SpringApplication.run(ActivityBookingSystemApplication.class, args);
    }

    // 系统启动后会执行 run 方法
    @Override
    public void run(String... args) throws Exception {
        // 初始化 Redis 库存，把数据库里活动的 remainingSlots 写入 Redis
        bookingService.initAllRedis();
        System.out.println("✅ Redis 活动库存初始化完成");
    }
}

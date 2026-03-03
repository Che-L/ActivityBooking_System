package com.project.activitybooking.controller;

import com.project.activitybooking.service.ActivityBookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/booking")
public class ActivityBookingController {

    @Autowired
    private ActivityBookingService bookingService;

    @PostMapping("/book")
    public String book(@RequestParam Long userId, @RequestParam Long activityId) throws Exception {
        bookingService.book(userId, activityId);
        return "Booking successful";
    }

    @PostMapping("/bookLua")
    public String bookLua(@RequestParam Long userId, @RequestParam Long activityId) throws Exception {
        bookingService.bookLua(userId, activityId);
        return "Booking successful (Lua)";
    }

    @PostMapping("/initAllRedis")
    public String initAllRedis() {
        bookingService.initAllRedis();
        return "Redis initialized";
    }
}
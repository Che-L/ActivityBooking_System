package com.project.activitybooking.controller;

import com.project.activitybooking.config.JwtUtil;
import com.project.activitybooking.entity.User;
import com.project.activitybooking.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public String register(@RequestBody User user) throws Exception {
        userService.register(user);
        return "Registration successful";
    }

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public String login(@RequestBody User user) {
        User found = userService.login(user.getUsername(), user.getPassword());
        return jwtUtil.generateToken(found.getUsername(), found.getRole());
    }
}
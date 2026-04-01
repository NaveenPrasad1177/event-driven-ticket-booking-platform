package com.booking.auth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoleTestController {

    @GetMapping("/api/user/test")
    public String userApi() {
        return "User API accessed";
    }

    @GetMapping("/api/admin/test")
    public String adminApi() {
        return "Admin API accessed";
    }
}
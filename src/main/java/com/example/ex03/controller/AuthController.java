package com.example.ex03.controller;

import com.example.ex03.service.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private RefreshTokenService refreshTokenService;

    // Giả lập API Login để tạo dữ liệu test
    @PostMapping("/login-mock")
    public ResponseEntity<?> mockLogin(@RequestHeader("X-User-Id") Long userId,
                                       @RequestHeader("X-Device-Id") String deviceId) {
        var token = refreshTokenService.createRefreshToken(userId, deviceId);
        return ResponseEntity.ok("Đã tạo Refresh Token: " + token.getToken() + " cho thiết bị: " + deviceId);
    }

    /**
     * Yêu cầu: Logout khỏi 1 thiết bị cụ thể
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logoutCurrentDevice(
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-Device-Id") String deviceId) {

        refreshTokenService.logoutDevice(userId, deviceId);
        return ResponseEntity.ok("Đã đăng xuất thành công khỏi thiết bị: " + deviceId);
    }

    /**
     * Yêu cầu: Logout khỏi TẤT CẢ thiết bị
     */
    @PostMapping("/logoutAllDevices")
    public ResponseEntity<?> logoutAllDevices(
            @RequestHeader("X-User-Id") Long userId) {

        refreshTokenService.logoutAllDevices(userId);
        return ResponseEntity.ok("Đã đăng xuất khỏi TẤT CẢ các thiết bị của user: " + userId);
    }
}
package com.example.ex03.service;

import com.example.ex03.entity.RefreshToken;
import com.example.ex03.entity.User;
import com.example.ex03.repository.RefreshTokenRepository;
import com.example.ex03.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    // Thời gian sống của Refresh Token (Ví dụ: 7 ngày)
    private final long REFRESH_TOKEN_EXPIRATION_MS = 7 * 24 * 60 * 60 * 1000L;

    /**
     * Yêu cầu: Cập nhật hàm tạo token có nhận thêm deviceId
     */
    @Transactional
    public RefreshToken createRefreshToken(Long userId, String deviceId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Xóa token cũ trên thiết bị này (nếu có) trước khi cấp mới
        refreshTokenRepository.deleteByUserIdAndDeviceId(userId, deviceId);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(Instant.now().plusMillis(REFRESH_TOKEN_EXPIRATION_MS));
        refreshToken.setDeviceId(deviceId);

        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Yêu cầu: Vô hiệu hóa phiên hiện tại
     */
    @Transactional
    public void logoutDevice(Long userId, String deviceId) {
        refreshTokenRepository.deleteByUserIdAndDeviceId(userId, deviceId);
    }

    /**
     * Yêu cầu: Vô hiệu hóa TẤT CẢ các phiên
     */
    @Transactional
    public void logoutAllDevices(Long userId) {
        refreshTokenRepository.deleteAllByUserId(userId);
    }

    /**
     * Yêu cầu: Cơ chế tự động dọn dẹp token hết hạn
     */
    @Transactional
    public void cleanUpExpiredTokens() {
        Instant now = Instant.now();
        refreshTokenRepository.deleteAllExpiredSince(now);
        System.out.println("Đã dọn dẹp các Refresh Token hết hạn vào lúc: " + now);
    }
}
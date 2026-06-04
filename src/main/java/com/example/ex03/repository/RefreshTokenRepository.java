package com.example.ex03.repository;

import com.example.ex03.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    // Tìm token
    Optional<RefreshToken> findByToken(String token);

    // 1. Xóa token của 1 user trên 1 thiết bị CỤ THỂ
    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.user.id = :userId AND r.deviceId = :deviceId")
    void deleteByUserIdAndDeviceId(Long userId, String deviceId);

    // 2. Xóa TẤT CẢ token của 1 user (Logout All Devices)
    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.user.id = :userId")
    void deleteAllByUserId(Long userId);

    // 3. Tự động dọn dẹp các token đã hết hạn
    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.expiryDate < :now")
    void deleteAllExpiredSince(Instant now);
}
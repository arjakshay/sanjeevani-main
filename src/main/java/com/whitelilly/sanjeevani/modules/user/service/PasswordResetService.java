package com.whitelilly.sanjeevani.modules.user.service;

import com.whitelilly.sanjeevani.common.exceptions.BusinessException;
import com.whitelilly.sanjeevani.modules.notification.service.EmailService;
import com.whitelilly.sanjeevani.modules.user.model.entity.PasswordResetToken;
import com.whitelilly.sanjeevani.modules.user.model.entity.User;
import com.whitelilly.sanjeevani.modules.user.repository.PasswordResetTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserService userService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void requestPasswordReset(String email) {
        try {
            User user = userService.findByEmail(email);

            // Invalidate any existing tokens for this user
            tokenRepository.invalidateAllTokensForUser(user);

            // Create new reset token
            PasswordResetToken resetToken = PasswordResetToken.createForUser(user);
            tokenRepository.save(resetToken);

            // Send reset email
            emailService.sendPasswordResetEmail(user.getEmail(), user.getName(), resetToken.getToken());

            log.info("Password reset requested for user: {}", email);

        } catch (Exception e) {
            // Don't reveal if user exists or not for security
            log.info("Password reset request for non-existent email: {}", email);
        }
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new BusinessException("Invalid or expired reset token"));

        if (!resetToken.isValid()) {
            throw new BusinessException("Invalid or expired reset token");
        }

        User user = resetToken.getUser();

        // Update password
        user.setPassword(passwordEncoder.encode(newPassword));
        userService.save(user);

        // Mark token as used
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        // Send confirmation email
        emailService.sendPasswordChangedEmail(user.getEmail(), user.getName());

        log.info("Password reset successful for user: {}", user.getEmail());
    }

    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userService.findById(userId);

        // Verify current password
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BusinessException("Current password is incorrect");
        }

        // Update to new password
        user.setPassword(passwordEncoder.encode(newPassword));
        userService.save(user);

        // Send confirmation email
        emailService.sendPasswordChangedEmail(user.getEmail(), user.getName());

        log.info("Password changed successfully for user: {}", user.getEmail());
    }

    public boolean validateResetToken(String token) {
        return tokenRepository.findByToken(token)
                .map(PasswordResetToken::isValid)
                .orElse(false);
    }

    // Clean up expired tokens every hour
    @Scheduled(fixedRate = 3600000) // 1 hour
    @Transactional
    public void cleanupExpiredTokens() {
        try {
            // First find how many tokens will be deleted
            List<PasswordResetToken> expiredTokens = tokenRepository.findExpiredTokens();
            int expiredCount = expiredTokens.size();

            // Then delete them
            tokenRepository.deleteExpiredTokens();

            if (expiredCount > 0) {
                log.info("Cleaned up {} expired password reset tokens", expiredCount);
            }
        } catch (Exception e) {
            log.error("Error cleaning up expired tokens", e);
        }
    }
}
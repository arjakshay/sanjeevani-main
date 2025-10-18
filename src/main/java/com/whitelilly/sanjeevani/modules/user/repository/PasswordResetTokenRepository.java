package com.whitelilly.sanjeevani.modules.user.repository;

import com.whitelilly.sanjeevani.modules.user.model.entity.PasswordResetToken;
import com.whitelilly.sanjeevani.modules.user.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, String> {
    Optional<PasswordResetToken> findByToken(String token);
    Optional<PasswordResetToken> findByUserAndUsedFalse(User user);

    @Modifying
    @Query("UPDATE PasswordResetToken prt SET prt.used = true WHERE prt.user = :user")
    void invalidateAllTokensForUser(@Param("user") User user);

    // Find expired tokens first, then delete them separately
    @Query("SELECT prt FROM PasswordResetToken prt WHERE prt.expiryDate < CURRENT_TIMESTAMP")
    List<PasswordResetToken> findExpiredTokens();

    @Modifying
    @Query("DELETE FROM PasswordResetToken prt WHERE prt.expiryDate < CURRENT_TIMESTAMP")
    void deleteExpiredTokens();
}

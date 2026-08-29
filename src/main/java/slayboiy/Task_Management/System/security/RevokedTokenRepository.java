package slayboiy.Task_Management.System.security;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface RevokedTokenRepository extends JpaRepository<RevokedTokenEntity, String> {

    void deleteByExpiresAtBefore(LocalDateTime expiresAt);
}

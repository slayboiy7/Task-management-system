package slayboiy.Task_Management.System.security;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;

@Service
public class TokenRevocationService {

    private final RevokedTokenRepository repository;
    private final JwtService jwtService;

    public TokenRevocationService(
            RevokedTokenRepository repository,
            JwtService jwtService
    ) {
        this.repository = repository;
        this.jwtService = jwtService;
    }

    @Transactional
    public void revoke(String token) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime expiresAt = LocalDateTime.ofInstant(
                jwtService.extractExpiration(token).toInstant(),
                ZoneOffset.UTC
        );

        repository.deleteByExpiresAtBefore(now);
        if (expiresAt.isAfter(now)) {
            repository.save(new RevokedTokenEntity(hash(token), expiresAt));
        }
    }

    public boolean isRevoked(String token) {
        return repository.existsById(hash(token));
    }

    private String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(
                    digest.digest(token.getBytes(StandardCharsets.UTF_8))
            );
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}

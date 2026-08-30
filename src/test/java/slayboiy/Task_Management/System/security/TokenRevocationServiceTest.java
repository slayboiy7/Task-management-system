package slayboiy.Task_Management.System.security;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TokenRevocationServiceTest {

    private final RevokedTokenRepository repository = mock(RevokedTokenRepository.class);
    private final JwtService jwtService = mock(JwtService.class);
    private final TokenRevocationService service = new TokenRevocationService(repository, jwtService);

    @Test
    void revokeStoresTokenHashUntilExpiration() {
        String token = "signed.jwt.token";
        when(jwtService.extractExpiration(token))
                .thenReturn(Date.from(Instant.now().plusSeconds(3600)));

        service.revoke(token);

        ArgumentCaptor<RevokedTokenEntity> captor = ArgumentCaptor.forClass(RevokedTokenEntity.class);
        verify(repository).save(captor.capture());
        assertEquals(64, captor.getValue().getTokenHash().length());
        assertNotEquals(token, captor.getValue().getTokenHash());
    }

    @Test
    void revokeDoesNotStoreExpiredToken() {
        String token = "expired.jwt.token";
        when(jwtService.extractExpiration(token))
                .thenReturn(Date.from(Instant.now().minusSeconds(1)));

        service.revoke(token);

        verify(repository, never()).save(any());
    }
}

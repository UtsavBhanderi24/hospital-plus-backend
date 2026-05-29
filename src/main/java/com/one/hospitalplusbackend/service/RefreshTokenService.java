package com.one.hospitalplusbackend.service;

import com.one.hospitalplusbackend.exception.UnauthorizedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class RefreshTokenService {

    @Value("${app.jwt.refresh-token-expiration-minutes}")
    private Long refreshTokenExpirationMinutes;

    private final Map<String, TokenData> tokenStore = new ConcurrentHashMap<>();

    public String createRefreshToken(String userId, String role) {

        String token = UUID.randomUUID().toString();

        TokenData tokenData = new TokenData(
                userId,
                role,
                LocalDateTime.now().plusMinutes(refreshTokenExpirationMinutes)
        );

        tokenStore.put(token, tokenData);

        log.info(
                "REFRESH_TOKEN_CREATED | userId={} | role={} | expiryAt={} | tokenCount={}",
                userId,
                role,
                tokenData.expiryAt(),
                tokenStore.size()
        );

        return token;
    }

    public TokenData validate(String token) {

        if (token == null || token.isBlank()) {
            log.error("REFRESH_TOKEN_VALIDATE_FAILED | reason=EMPTY_TOKEN");
            throw new UnauthorizedException("Refresh token is required");
        }

        log.info(
                "REFRESH_TOKEN_VALIDATE_REQUEST | tokenExists={} | tokenCount={}",
                tokenStore.containsKey(token),
                tokenStore.size()
        );

        TokenData data = tokenStore.get(token);

        if (data == null) {
            log.error(
                    "REFRESH_TOKEN_INVALID | reason=NOT_FOUND_IN_MEMORY | tokenCount={}",
                    tokenStore.size()
            );
            throw new UnauthorizedException("Invalid refresh token");
        }

        if (data.expiryAt().isBefore(LocalDateTime.now())) {
            tokenStore.remove(token);

            log.error(
                    "REFRESH_TOKEN_EXPIRED | userId={} | role={} | expiryAt={} | now={} | tokenCount={}",
                    data.userId(),
                    data.role(),
                    data.expiryAt(),
                    LocalDateTime.now(),
                    tokenStore.size()
            );

            throw new UnauthorizedException("Refresh token expired");
        }

        log.info(
                "REFRESH_TOKEN_VALIDATED | userId={} | role={} | expiryAt={}",
                data.userId(),
                data.role(),
                data.expiryAt()
        );

        return data;
    }

    public void delete(String token) {

        if (token == null || token.isBlank()) {
            return;
        }

        tokenStore.remove(token);

        log.info(
                "REFRESH_TOKEN_DELETED | tokenCount={}",
                tokenStore.size()
        );
    }

    public record TokenData(
            String userId,
            String role,
            LocalDateTime expiryAt
    ) {
    }
}
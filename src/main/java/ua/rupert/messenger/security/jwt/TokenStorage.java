package ua.rupert.messenger.security.jwt;

public record TokenStorage(String accessToken, String accessTokenExpiry,
                           String refreshToken, String refreshTokenExpiry) {
}

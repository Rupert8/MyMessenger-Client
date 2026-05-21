package ua.rupert.messenger.service;

import lombok.extern.slf4j.Slf4j;
import org.glassfish.grizzly.http.server.util.Mapper;
import tools.jackson.databind.ObjectMapper;
import ua.rupert.messenger.security.jwt.TokenRepository;
import ua.rupert.messenger.security.jwt.TokenStorage;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Slf4j
public class JwtAuthenticationService {
    private final TokenRepository tokenRepository = TokenRepository.TokenRepositoryHelper.getInstance();
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper mapper = TokenRepository.getObjectMapper();

    public HttpResponse<String> getJwtTokensHttpResponse(String header) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/jwt/json_token"))
                .header("Authorization", header)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        return this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public HttpResponse<String> refreshToken(String refreshToken) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/jwt/refresh"))
                .header("Authorization", "Bearer " + refreshToken)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    public boolean refreshToken() throws IOException, InterruptedException {
        var refreshToken = tokenRepository.loadTokens().refreshToken();

        if(refreshToken == null) return false;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/jwt/refresh"))
                .header("Authorization", "Bearer " + refreshToken)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if(response.statusCode() == 200) {
            var storage = tokenRepository.loadTokens();
            saveNewAccessToken(response, storage);
        } else {
            log.error(String.valueOf(response.statusCode()));
            return false;
        };

        return true;
    }

    public void saveNewAccessToken(HttpResponse<String> response, TokenStorage tokenStorage) {
        var accessToken = this.mapper.readValue(response.body(), TokenStorage.class);
        var newTokens = new TokenStorage(
                accessToken.accessToken(),
                accessToken.accessTokenExpiry(),
                tokenStorage.refreshToken(),
                tokenStorage.refreshTokenExpiry());

        this.tokenRepository.saveTokens(newTokens);
    }
}

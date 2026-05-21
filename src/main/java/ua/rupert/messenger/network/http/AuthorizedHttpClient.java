package ua.rupert.messenger.network.http;

import javafx.collections.FXCollections;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;
import ua.rupert.messenger.handler.TokenExpiredHandler;
import ua.rupert.messenger.security.jwt.TokenRepository;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class AuthorizedHttpClient {
    private final HttpClient client = HttpClient.newHttpClient();
    private final TokenExpiredHandler tokenExpiredHandler = new TokenExpiredHandler();
    private final TokenRepository tokenRepository = TokenRepository.TokenRepositoryHelper.getInstance();
    private final ObjectMapper objectMapper = TokenRepository.getObjectMapper();

    public <T> List<T> getList(HttpRequest.Builder requestBuilder, Class<T[]> responseType) throws IOException, InterruptedException {
        String accessToken = tokenRepository.loadTokens().accessToken();
        requestBuilder.setHeader("Authorization", "Bearer " + accessToken);

        HttpRequest request = requestBuilder.build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return switch (response.statusCode()) {
            case 200 -> handleSuccess(response.body(), responseType);
            case 401 -> handleUnauthorized(requestBuilder, responseType);
            default -> handleFailure(response.statusCode());
        };
    }

    private <T> List<T> handleSuccess (String body, Class<T[]> responseType) throws IOException, InterruptedException {
        T[] chatHistory = objectMapper.readValue(body, responseType);
        log.info("List loaded successfully");
        return FXCollections.observableArrayList(Arrays.asList(chatHistory));
    }

    private <T> List<T> handleUnauthorized (HttpRequest.Builder requestBuilder, Class<T[]> responseType) throws IOException, InterruptedException {
        if(tokenExpiredHandler.handle()) {
            return getList(requestBuilder, responseType);
        }
        log.error("List loading unauthorized");
        return FXCollections.observableArrayList();
    }

    private <T> List<T> handleFailure (int statusCode) {
        log.error("List loading failed, status code {}", statusCode);
        return FXCollections.observableArrayList();
    }

}

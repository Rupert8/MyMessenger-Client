package ua.rupert.messenger.service;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;
import ua.rupert.messenger.dto.UserDto;
import ua.rupert.messenger.security.jwt.TokenRepository;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Slf4j
public class UserService {
    private final HttpClient httpClient = HttpClient.newHttpClient();

    private final ObjectMapper mapper = TokenRepository.getObjectMapper();

    public UserDto getUserInfo(String accessToken) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/auth/authenticationUser"))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();

        var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return mapper.readValue(response.body(), UserDto.class);
        } else {
            log.error("Status {}", response.statusCode());
            log.error("Body {}", response.body());
            return null;
        }
    }
}

package ua.rupert.messenger.service;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;
import ua.rupert.messenger.dto.RegistrationDto;
import ua.rupert.messenger.security.jwt.TokenRepository;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.ExecutionException;


@Slf4j
public class RegistrationService {
    private final ObjectMapper mapper = TokenRepository.getObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)
            .build();

    public boolean registration(String username, String firstName, String lastName, String password) throws InterruptedException, IOException, ExecutionException {

        var jsonBody = mapper.writeValueAsString(new RegistrationDto(username, firstName, lastName, password));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/auth/registration"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 201) {
            log.info("Registration Successful");
            return true;
        } else {
            log.info("Registration Failed");
            return false;
        }
    }
}

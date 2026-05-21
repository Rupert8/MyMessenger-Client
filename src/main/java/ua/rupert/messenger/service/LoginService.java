package ua.rupert.messenger.service;

import javafx.application.Platform;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;
import ua.rupert.messenger.Application;
import ua.rupert.messenger.concurrent.ThreadManager;
import ua.rupert.messenger.exception.JwtExpiredException;
import ua.rupert.messenger.security.jwt.TokenRepository;
import ua.rupert.messenger.security.jwt.TokenStorage;
import ua.rupert.messenger.utils.window.ScreenManagerUtils;
import ua.rupert.messenger.websocket.ConnectionStompService;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Base64;
import java.util.concurrent.ExecutionException;

@Slf4j
public class LoginService {
    private final ObjectMapper mapper = TokenRepository.getObjectMapper();
    private final TokenRepository tokenRepository = TokenRepository.TokenRepositoryHelper.getInstance();
    private final ScreenManagerUtils screenManagerUtils = new ScreenManagerUtils();
    private final UserService userService = new UserService();
    private final JwtAuthenticationService jwtService = new JwtAuthenticationService();

    public void basicLogin(String username, String password) throws IOException, InterruptedException, ExecutionException {
        String auth = "Basic " + Base64.getEncoder().
                encodeToString((username + ":" + password).getBytes());

        HttpResponse<String> response = jwtService.getJwtTokensHttpResponse(auth);

        if (response.statusCode() == 200) {
            saveJwtTokens(response);
            initializeUserSession(response);
            switchChatWindow();
        } else {
            log.error("Login Failed");
            log.info("Status {}", response.statusCode());
            log.info("Body {}", response.body());
        }
    }

    private void initializeUserSession(HttpResponse<String> response) throws ExecutionException, InterruptedException, IOException {
        ConnectionStompService.getInstance().connect();
        TokenRepository.setUserDto(userService.getUserInfo(this.mapper.readValue(response.body(), TokenStorage.class).accessToken()));
    }

    private void saveJwtTokens(HttpResponse<String> response) {
        log.info("Login Successful");

        var tokens = this.mapper.readValue(response.body(), TokenStorage.class);
        this.tokenRepository.saveTokens(tokens);
    }

    public void loginWithJwt() throws IOException, InterruptedException, ExecutionException {
        var tokenStorage = this.tokenRepository.loadTokens();
        if (tokenStorage == null) {
            log.info("No saved tokens found.");
            return;
        }

        var refreshToken = tokenStorage.refreshToken();

        if(Instant.now().isBefore(Instant.parse(tokenStorage.refreshTokenExpiry()))){

            ThreadManager.run(() -> {
                try {
                    HttpResponse<String> response = jwtService.refreshToken(refreshToken);

                    if (response.statusCode() == 200) {
                        saveNewAccessToken(response, tokenStorage);
                        initializeUserSession(response);
                        switchChatWindow();
                    } else if (response.statusCode() == 403) {
                        log.info("User is not authorized");
                    } else {
                        log.info("Status {}", response.statusCode());
                        log.info("Body {}", response.body());
                    }
                } catch (ExecutionException | InterruptedException | IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }

        throw new JwtExpiredException();
    }


    private void switchChatWindow() {
        Platform.runLater(() ->
        {
            try {
                this.screenManagerUtils.switchScene("/ua/rupert/messenger/fxml/ChatWindow.fxml", Application.getPrimaryStage());
            } catch (IOException e) {
                log.error("Error changes scene", e);
            }
        });
    }

    private void saveNewAccessToken(HttpResponse<String> response, TokenStorage tokenStorage) {
        var accessToken = this.mapper.readValue(response.body(), TokenStorage.class);
        var newTokens = new TokenStorage(
                accessToken.accessToken(),
                accessToken.accessTokenExpiry(),
                tokenStorage.refreshToken(),
                tokenStorage.refreshTokenExpiry());

        this.tokenRepository.saveTokens(newTokens);
    }

}

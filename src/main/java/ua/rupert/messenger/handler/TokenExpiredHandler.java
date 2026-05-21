package ua.rupert.messenger.handler;

import javafx.application.Platform;
import lombok.extern.slf4j.Slf4j;
import ua.rupert.messenger.Application;
import ua.rupert.messenger.service.JwtAuthenticationService;
import ua.rupert.messenger.utils.window.ScreenManagerUtils;

import java.io.IOException;

@Slf4j
public class TokenExpiredHandler {
    private final JwtAuthenticationService authService =  new JwtAuthenticationService();
    private final ScreenManagerUtils manager = new ScreenManagerUtils();

    public boolean handle(){
        log.info("Token is expired");

        try {
            boolean success = authService.refreshToken();

            if (!success) {
                redirectToLogin();
                return false;
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            redirectToLogin();
        }

        return true;
    }

    private void redirectToLogin() {
        Platform.runLater(() -> {
            try {
                manager.switchScene("ua/rupert/messenger/fxml/Login.fxml", Application.getPrimaryStage());
            } catch (IOException e) {
                log.error(e.getMessage());
                throw new RuntimeException(e);
            }
            log.info("Refresh Token теж недійсний. Потрібен повний релогін.");
        });
    }
}

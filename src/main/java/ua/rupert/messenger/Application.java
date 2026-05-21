package ua.rupert.messenger;

import javafx.application.Platform;
import javafx.stage.Stage;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import ua.rupert.messenger.handler.TokenExpiredHandler;
import ua.rupert.messenger.service.LoginService;
import ua.rupert.messenger.utils.window.ScreenManagerUtils;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Slf4j
public class Application extends javafx.application.Application {
    @Getter
    private static Stage primaryStage;

    private final TokenExpiredHandler tokenExpiredHandler = new TokenExpiredHandler();
    private final LoginService loginService = new LoginService();
    private final ScreenManagerUtils screenManagerUtils = new ScreenManagerUtils();

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        screenManagerUtils.switchScene("/ua/rupert/messenger/fxml/Login.fxml", primaryStage);
//        if (isAutoLogin()) {
//
//            fetchUserData();
//
//
//        } else {
//            screenManagerUtils.switchScene("/ua/rupert/messenger/fxml/Login.fxml", primaryStage);
//            primaryStage.show();
//        }
    }

    private boolean isAutoLogin() {
        return tokenExpiredHandler.handle();
    }



}

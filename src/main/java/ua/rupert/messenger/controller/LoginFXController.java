package ua.rupert.messenger.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import lombok.extern.slf4j.Slf4j;
import ua.rupert.messenger.Application;
import ua.rupert.messenger.exception.JwtExpiredException;
import ua.rupert.messenger.service.LoginService;
import ua.rupert.messenger.utils.window.ScreenManagerUtils;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.concurrent.ExecutionException;

@Slf4j
public class LoginFXController implements Initializable {
    private final LoginService loginService = new LoginService();
    private final ScreenManagerUtils screenManagerUtils = new ScreenManagerUtils();
    @FXML
    private Button minimizeButton, fullButton, closeButton;
    @FXML
    private Button loginButton, loginGoogleButton;
    @FXML
    private RadioButton RememberMeRadioButton;
    @FXML
    private Label forgotPasswordLabel, RegisterLabel;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;

    public void toRegisterScreen() throws IOException {
        this.screenManagerUtils.switchScene("/ua/rupert/messenger/fxml/Registration.fxml", Application.getPrimaryStage());
    }

    public void basicLogin() throws IOException, InterruptedException, ExecutionException {
        String username = usernameField.getText();
        String password = passwordField.getText();
        this.loginService.basicLogin(username, password);
    }

    public void loginWithJwt() {
        try {
            log.info("Attempting to login with jwt token");
            this.loginService.loginWithJwt();
        } catch (JwtExpiredException jwt) {
            log.error("User must authenticate with login and password");
        } catch (IOException | InterruptedException | ExecutionException e) {
            log.error(e.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        usernameField.setText("Sava");
        passwordField.setText("1111");
        loginWithJwt();
    }
}

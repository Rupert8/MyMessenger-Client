package ua.rupert.messenger.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import ua.rupert.messenger.Application;
import ua.rupert.messenger.service.LoginService;
import ua.rupert.messenger.service.RegistrationService;
import ua.rupert.messenger.utils.window.ScreenManagerUtils;

import java.io.IOException;
import java.util.concurrent.ExecutionException;


public class RegistrationFXController {
    private final RegistrationService registrationService = new RegistrationService();
    private final LoginService loginService = new LoginService();
    private final ScreenManagerUtils screenManagerUtils = new ScreenManagerUtils();

    @FXML
    private TextField firstNameField, lastNameField, usernameField, passwordField;
    @FXML
    private Button registerButton, googleRegisterButton;
    @FXML
    private Button minimizeButton, fullButton, closeButton;

    public void registration() throws IOException, InterruptedException, ExecutionException {
        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (registrationService.registration(username, firstName, lastName, password)) {
            loginService.basicLogin(username, password);
            screenManagerUtils.switchScene("/ua/rupert/messenger/fxml/ChatWindow.fxml", Application.getPrimaryStage());
        }
    }

    public void toLoginScreen() throws IOException {
        screenManagerUtils.switchScene("/ua/rupert/messenger/fxml/Login.fxml", Application.getPrimaryStage());
    }
}

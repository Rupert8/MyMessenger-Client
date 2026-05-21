package ua.rupert.messenger.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import ua.rupert.messenger.dto.UserDto;
import ua.rupert.messenger.security.jwt.TokenRepository;
import ua.rupert.messenger.service.ChatService;
import ua.rupert.messenger.service.UserService;
import ua.rupert.messenger.utils.config.ApiConfig;
import ua.rupert.messenger.window.ProfileWindowManager;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ResourceBundle;

@Slf4j
public class ProfileFXController implements Initializable {
    @Setter
    private StackPane mainPain;

    @FXML
    private Label userName, userRealName, userMainFullName;
    @FXML
    private ImageView userImage;

    private final ProfileWindowManager windowManager = new ProfileWindowManager();
    private final ChatService chatService = new ChatService();

    public void showChangeName() throws IOException {
        windowManager.openChangeDialog(this.mainPain);
    }

    public void closeWindow() throws IOException {
        windowManager.closeWindowDialog(this.mainPain);
    }

    public void configureUserInformation() {
        if(userName == null) {}
        else {
            var user = TokenRepository.getUserDto();

            userImage.setImage(user.image());
            userName.setText(user.username());
            String fullName = user.firstName() + " " + user.lastName();
            userRealName.setText(fullName);
            userMainFullName.setText(fullName);}
    }

    private void addUserImage(Image userImage) {
        UserDto oldUser = TokenRepository.getUserDto();
        var newUser = UserDto.builder()
                .id(oldUser.id())
                .username(oldUser.username())
                .firstName(oldUser.firstName())
                .lastName(oldUser.lastName())
                .imagePath(oldUser.imagePath())
                .chats(oldUser.chats())
                .createdAt(oldUser.createdAt())
                .image(userImage)
                .build();

        TokenRepository.setUserDto(newUser);
    }

    public void chooseImage() throws IOException, URISyntaxException, InterruptedException {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Image");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image File", "*.png", "*.jpg", "*.jpeg"));

        File selectedFile = fileChooser.showOpenDialog(mainPain.getScene().getWindow());

        if(selectedFile != null) {
            System.out.println("Файл вибрано");
            var image = new Image(selectedFile.toURI().toString(), 400, 400, true, true);
            userImage.setImage(image);

            changeMainUser(image);
            chatService.changeUserImage(selectedFile);

        } else {
            log.info("Вибір скасовано");
        }
    }

    private static void changeMainUser(Image image) {
        var oldUser = TokenRepository.getUserDto();

        var newUser = UserDto.builder()
                .id(oldUser.id())
                .username(oldUser.username())
                .firstName(oldUser.firstName())
                .lastName(oldUser.lastName())
                .image(image)
                .createdAt(oldUser.createdAt())
                .chats(oldUser.chats())
                .build();
        TokenRepository.setUserDto(newUser);
    }


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configureUserInformation();
    }
}

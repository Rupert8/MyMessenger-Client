package ua.rupert.messenger.service;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import ua.rupert.messenger.dto.ShowScreenUserDto;
import ua.rupert.messenger.security.jwt.TokenRepository;

import java.io.IOException;
import java.util.Objects;

public class UserListCellService extends ListCell<ShowScreenUserDto> {
    @FXML private HBox cellRoot;
    @FXML private Label userNameLabel;
    @FXML private Label lastMessageLabel;
    @FXML private ImageView avatarImage;

    private FXMLLoader loader;

    @Override
    protected void updateItem(ShowScreenUserDto user, boolean empty) {
        super.updateItem(user, empty);

        if (empty || user == null) {
            setGraphic(null);
        } else {
            if (loader == null) {

                loader = new FXMLLoader(getClass().getResource("/ua/rupert/messenger/fxml/UserCell.fxml"));
                loader.setController(this);
                try {
                    loader.load();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            userNameLabel.setText(user.username().replace("&" + TokenRepository.getUserDto().username(), ""));
            lastMessageLabel.setText(user.lastContent());

            if(user.image() != null) {
                avatarImage.setImage(user.image());
            } else {
                avatarImage.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/ua/rupert/messenger/icons/basic-user-icon.png"))));
            }

//            Circle circle = new Circle(45,45, 45);
//            avatarImage.setClip(circle);

            setGraphic(cellRoot);
        }
    }
}

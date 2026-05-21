package ua.rupert.messenger.utils.window;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Objects;

@Getter
@Slf4j
@RequiredArgsConstructor
public class ScreenManagerUtils {
    private Object currentController;

    private Stage setPrimaryStageProperties(Stage primaryStage) {
        try {
            Image image = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/ua/rupert/messenger/icons/MyMessenger-Photoroom.png")));
            primaryStage.getIcons().add(image);
        } catch (Exception e) {
            log.error(e.getMessage());
        }

        primaryStage.setTitle("MyMessenger");
        return primaryStage;
    }

    public void switchScene(String fxmlPath, Stage primaryStage) throws IOException {
        var stage = setPrimaryStageProperties(primaryStage);
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = fxmlLoader.load();
        this.currentController = fxmlLoader.getController();

        if (stage.getScene() == null) {
            Scene scene = new Scene(root, 800, 650);
            stage.setScene(scene);
        } else {
            stage.getScene().setRoot(root);
        }

        stage.show();
    }


}

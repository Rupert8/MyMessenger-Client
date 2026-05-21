package ua.rupert.messenger.window;

import javafx.animation.ScaleTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import ua.rupert.messenger.controller.ProfileFXController;

import java.io.IOException;

public class ProfileWindowManager {

    public void openChangeDialog(StackPane mainPain) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/ua/rupert/messenger/fxml/ChangeName.fxml"));
        Parent root = loader.load();

        Region overlay = new Region();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.3);");

        ProfileFXController controller = loader.getController();
        mainPain.getChildren().addAll(overlay, root);
        mainPain.setVisible(true);
        controller.setMainPain(mainPain);

        root.setScaleX(0.8);
        root.setScaleY(0.8);
        ScaleTransition st = new ScaleTransition(Duration.millis(200), root);
        st.setToX(1.0);
        st.setToY(1.0);
        st.play();
    }

    public void closeWindowDialog(StackPane mainPain) throws IOException {
        mainPain.getChildren().removeLast();

        if(!mainPain.getChildren().isEmpty()) {
            mainPain.getChildren().removeLast();
        }
    }

}

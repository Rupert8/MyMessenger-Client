package ua.rupert.messenger.animations;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.util.Duration;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SideMenuDrawer {
    private final Region sideMenu;
    private final Node overlay;

    public void showMenu() {
        sideMenu.setVisible(true);
        overlay.setVisible(true);
        overlay.setMouseTransparent(false);

        TranslateTransition menuSlide = new TranslateTransition(Duration.millis(300), sideMenu);
        menuSlide.setFromX(-sideMenu.getWidth());
        menuSlide.setToX(0);

        FadeTransition fadeInput = new FadeTransition(Duration.millis(300), overlay);
        fadeInput.setFromValue(0);
        fadeInput.setToValue(0.5);

        ParallelTransition pt = new ParallelTransition(menuSlide, fadeInput);
        pt.play();
    }

    public void hideMenu() {
        TranslateTransition menuSlide = new TranslateTransition(Duration.millis(1000), sideMenu);
        menuSlide.setToX(-sideMenu.getWidth());

        FadeTransition fadeInput = new FadeTransition(Duration.millis(1000), overlay);
        fadeInput.setToValue(0);

        ParallelTransition pt = new ParallelTransition(menuSlide, fadeInput);
        pt.setOnFinished(e -> {
            sideMenu.setVisible(false);
            overlay.setVisible(false);
            overlay.setMouseTransparent(true);
        });
        pt.play();
    }
}

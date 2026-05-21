package ua.rupert.messenger.controller;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import ua.rupert.messenger.dto.ChatMessageDto;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class MessageCellController {
    @FXML private HBox cellRoot;
    @FXML private Label dateLabel;
    @FXML private Label messageLabel;

    public void setMessage(ChatMessageDto msg, boolean isMine) {
        messageLabel.setText(msg.content());
        dateLabel.setText(formatTime(msg.timestamp()));

        // ДОДАЙТЕ ЦЕ: дозволяє тексту переноситись і обмежує ширину
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(350); // Максимальна ширина хмаринки
        messageLabel.setMinHeight(Region.USE_PREF_SIZE);

        if (isMine) {
            cellRoot.setAlignment(Pos.CENTER_RIGHT);
            messageLabel.setStyle(
                    "-fx-background-color: #2b5278; " +
                            "-fx-background-radius: 15 15 0 15; " + // Закруглення
                            "-fx-padding: 8 12 8 12;" // Відступи тексту від країв хмаринки
            );
        } else {
            cellRoot.setAlignment(Pos.CENTER_LEFT);
            messageLabel.setStyle(
                    "-fx-background-color: #182533; " +
                            "-fx-background-radius: 15 15 15 0; " +
                            "-fx-padding: 8 12 8 12;"
            );
        }
    }

    private String formatTime(Instant timestamp) {
        if (timestamp == null) return "";

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm")
                .withZone(ZoneId.systemDefault());

        return formatter.format(timestamp);
    }
}

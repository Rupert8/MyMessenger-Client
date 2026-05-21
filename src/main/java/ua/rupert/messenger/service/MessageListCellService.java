package ua.rupert.messenger.service;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.ListCell;
import ua.rupert.messenger.controller.MessageCellController;
import ua.rupert.messenger.dto.ChatMessageDto;
import ua.rupert.messenger.security.jwt.TokenRepository;

import java.io.IOException;

public class MessageListCellService extends ListCell<ChatMessageDto> {
    private FXMLLoader loader;
    private Node root;
    private MessageCellController controller;


    @Override
    protected void updateItem(ChatMessageDto msg, boolean empty) {
        super.updateItem(msg, empty);

        if (empty || msg == null) {
            setGraphic(null);
        } else {
            if (loader == null) {
                loader = new FXMLLoader(getClass().getResource("/ua/rupert/messenger/fxml/MessageCell.fxml"));
                try {
                    root = loader.load();
                    controller = loader.getController();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            String currentUsername = TokenRepository.getUserDto().username();
            boolean isMine = msg.senderName().equals(currentUsername);

            controller.setMessage(msg, isMine);

            setGraphic(root);
        }
    }
}

package ua.rupert.messenger.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import ua.rupert.messenger.dto.ChatMessageDto;

import java.lang.reflect.Type;

@Slf4j
public class StompHandler implements StompFrameHandler {
    @Override
    public Type getPayloadType(StompHeaders headers) {
        return ChatMessageDto.class;
    }

    @Override
    public void handleFrame(StompHeaders headers, Object payload) {
        var chatMessage =  (ChatMessageDto) payload;

        log.info("New message from {}: {}", chatMessage.senderName(), chatMessage.content());
    }
}

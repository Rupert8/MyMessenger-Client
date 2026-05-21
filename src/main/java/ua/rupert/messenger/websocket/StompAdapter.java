package ua.rupert.messenger.websocket;


import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.stomp.*;
import ua.rupert.messenger.dto.ResponseMessage;

import java.lang.reflect.Type;

@Slf4j
public class StompAdapter extends StompSessionHandlerAdapter {
    @Override
    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
        session.subscribe("/user/queue/messages", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return ResponseMessage.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                ResponseMessage responseMessage = (ResponseMessage) payload;
                log.info("New message from {}: {}", responseMessage.senderName(), responseMessage.content());
            }
        });
    }

    @Override
    public void handleException(StompSession session, StompCommand command, StompHeaders headers, byte[] payload, Throwable exception) {
        log.error("STOMP Error from {}: {}", command.name(), exception.getMessage());
    }

    @Override
    public void handleTransportError(StompSession session, Throwable exception) {
        log.error("STOMP Transport Error from {}: {}", exception.getMessage(), exception.getMessage());
    }


}

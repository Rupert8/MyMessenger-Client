    package ua.rupert.messenger.websocket;

    import com.fasterxml.jackson.databind.ObjectMapper;
    import com.fasterxml.jackson.databind.SerializationFeature;
    import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
    import lombok.AccessLevel;
    import lombok.Getter;
    import lombok.NoArgsConstructor;
    import lombok.extern.slf4j.Slf4j;
    import org.springframework.messaging.converter.MappingJackson2MessageConverter;
    import org.springframework.messaging.simp.stomp.StompHeaders;
    import org.springframework.messaging.simp.stomp.StompSession;
    import org.springframework.web.socket.WebSocketHttpHeaders;
    import org.springframework.web.socket.client.standard.StandardWebSocketClient;
    import org.springframework.web.socket.messaging.WebSocketStompClient;
    import ua.rupert.messenger.security.jwt.TokenRepository;

    import java.util.concurrent.ExecutionException;

    @Slf4j
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public final class ConnectionStompService {
        @Getter
        private static StompSession stompSession;

        private static ConnectionStompService instance;
        private final String connectUrl = "ws://localhost:8080/ws-messenger";

        public static synchronized ConnectionStompService getInstance() {
            if (instance == null) {
                instance = new ConnectionStompService();
            }

            return instance;
        }

        public void connect() throws ExecutionException, InterruptedException {
            var standardWebSocketClient = new StandardWebSocketClient();
            var stompClient = new WebSocketStompClient(standardWebSocketClient);

            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
            objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

            var converter = new MappingJackson2MessageConverter();
            converter.setObjectMapper(objectMapper);

            stompClient.setMessageConverter(converter);

            var tokenRepository = TokenRepository.TokenRepositoryHelper.getInstance();
            var accessToken = tokenRepository.loadTokens().accessToken();

            var webSocketHeader = new WebSocketHttpHeaders();
            webSocketHeader.add("Authorization", "Bearer " + accessToken);

            var stompHeader = new StompHeaders();
            stompHeader.add("Authorization", "Bearer " + accessToken);

            stompSession = stompClient.connectAsync(
                    connectUrl,
                    webSocketHeader,
                    stompHeader,
                    new StompAdapter()
            ).get();

            stompSession.subscribe("/user/queue/messages", new StompAdapter());
        }

        public void disconnect() {
            if (stompSession != null && stompSession.isConnected()) {
                stompSession.disconnect();
                stompSession = null;
                log.info("Disconnected");
            }
        }
    }

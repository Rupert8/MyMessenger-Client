package ua.rupert.messenger.service;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.image.Image;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.stomp.StompSession;
import ua.rupert.messenger.Application;
import ua.rupert.messenger.dto.*;
import ua.rupert.messenger.network.http.AuthorizedHttpClient;
import ua.rupert.messenger.network.http.HTTPRequestMultipartBody;
import ua.rupert.messenger.security.jwt.TokenRepository;
import ua.rupert.messenger.utils.config.ApiConfig;
import ua.rupert.messenger.utils.window.ScreenManagerUtils;
import ua.rupert.messenger.websocket.ConnectionStompService;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Slf4j
public class ChatService {
    private final StompSession session = ConnectionStompService.getStompSession();
    private final HttpClient client = HttpClient.newHttpClient();
    private final ScreenManagerUtils screenManagerUtils = new ScreenManagerUtils();
    private final TokenRepository tokenRepository = TokenRepository.TokenRepositoryHelper.getInstance();
    private final AuthorizedHttpClient authClient = new AuthorizedHttpClient();

    public ChatMessageDto sendMessage(String senderName, String recipientName, String message) {
        if (this.session != null && this.session.isConnected()) {
            var chatMessageDto = ChatMessageDto.builder()
                    .senderName(senderName)
                    .recipientName(recipientName)
                    .content(message)
                    .timestamp(Instant.now())
                    .status(MessageStatus.RECEIVED)
                    .build();
            this.session.send("/app/chat.send", chatMessageDto);
            log.info("Sent message to {} ", recipientName);
            return chatMessageDto;
        } else {
            log.error("Session is null");
        }

        return null;
    }

    public void changeUserImage(File file) throws IOException, URISyntaxException, InterruptedException {
        String accessToken = tokenRepository.loadTokens().accessToken();

        HTTPRequestMultipartBody multipartBody = new HTTPRequestMultipartBody.Builder()
                .addPart("file", file, "image/jpeg", file.getName())
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(ApiConfig.SERVER_PATH + "/api/image/change"))
                .header("Content-Type", multipartBody.getContentType())
                .header("Authorization", "Bearer " + accessToken)
                .POST(HttpRequest.BodyPublishers.ofByteArray(multipartBody.getBytes()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if(response.statusCode() == 200) {
            log.info("Successfully uploaded image");
        } else {
            log.error("Failed to upload image"  + " " +  response.statusCode() + " " + response.body() );
        }
    }

    public void logout() throws URISyntaxException, IOException, InterruptedException {
        String refreshToken = tokenRepository.loadTokens().refreshToken();

        var request = HttpRequest.newBuilder()
                .uri(new URI(ApiConfig.SERVER_PATH + "/jwt/logout"))
                .header("Authorization", "Bearer " + refreshToken)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 204) {
            session.disconnect();
            tokenRepository.clearTokens();
            screenManagerUtils.switchScene("/ua/rupert/messenger/fxml/Login.fxml", Application.getPrimaryStage());
        }
    }

    public ObservableList<ChatMessageDto> loadChatHistory(String senderUsername, String recipientUsername) throws IOException, InterruptedException {
        var uri = URI.create(String.format("%s/api/chatHistory?senderName=%s&recipientName=%s",
                ApiConfig.SERVER_PATH, encode(senderUsername), encode(recipientUsername)));

        var builder = HttpRequest.newBuilder()
                .uri(uri)
                .GET();

        return FXCollections.observableArrayList(authClient.getList(builder, ChatMessageDto[].class));
    }

    private String encode(String path) {
        return URLEncoder.encode(path, StandardCharsets.UTF_8);
    }

    public ObservableList<SearchUserDto> searchUser(String username) throws IOException, InterruptedException {
        var uri = URI.create(String.format("%s/api/user?username=%s",
                ApiConfig.SERVER_PATH, encode(username)));

        var builder = HttpRequest.newBuilder()
                .uri(uri)
                .GET();

        return FXCollections.observableArrayList(authClient.getList(builder, SearchUserDto[].class));
    }
}

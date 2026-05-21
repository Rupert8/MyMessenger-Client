package ua.rupert.messenger.dto;

import javafx.scene.image.Image;
import lombok.Builder;

import java.time.Instant;
import java.util.List;

@Builder
public record UserDto(
        Long id,
        String username,
        String firstName,
        String lastName,
        List<ChatDto> chats,
        Instant createdAt,
        Image image,
        String imagePath
) {
}

package ua.rupert.messenger.dto;

import java.time.Instant;
import java.util.List;

public record ChatDto(
        Long id,
        String keyName,
        List<Long> usersId,
        String displayName,
        List<ChatMessageDto> messages,
        Instant createdAt
) {
}

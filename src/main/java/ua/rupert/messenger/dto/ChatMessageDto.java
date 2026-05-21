package ua.rupert.messenger.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.Date;

@Builder
public record ChatMessageDto(String senderName,
                             String recipientName,
                             String content,
                             Instant timestamp,
                             MessageStatus status) {
}

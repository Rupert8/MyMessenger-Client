package ua.rupert.messenger.dto;

import java.time.Instant;

public record ResponseMessage(String senderName,
                              String content,
                              Instant date) {
}

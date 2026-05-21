package ua.rupert.messenger.dto;

import lombok.Builder;

@Builder
public record SearchUserDto(String imagePath,
                            String username) {

}

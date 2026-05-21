package ua.rupert.messenger.dto;


import javafx.scene.image.Image;
import lombok.Builder;

@Builder
public record ShowScreenUserDto(Image image,
                                String username,
                                String lastContent) {
}

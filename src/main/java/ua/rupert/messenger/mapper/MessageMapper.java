package ua.rupert.messenger.mapper;

import javafx.scene.image.Image;
import ua.rupert.messenger.dto.ChatDto;
import ua.rupert.messenger.dto.SearchUserDto;
import ua.rupert.messenger.dto.ShowScreenUserDto;
import ua.rupert.messenger.security.jwt.TokenRepository;
import ua.rupert.messenger.utils.config.ApiConfig;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MessageMapper {

    public List<ShowScreenUserDto> chatDtoToShowUserDto(List<ChatDto> chatDto) {
        var userDtoList = new ArrayList<ShowScreenUserDto>();
        for (ChatDto chat : chatDto) {
            var user = ShowScreenUserDto.builder()
                    .username(chat.displayName().replace(TokenRepository.getUserDto().username() + "&", ""))
                    .lastContent(chat.messages().getLast().content())
                    .build();

            userDtoList.add(user);
        }

        return userDtoList;
    }

    public List<ShowScreenUserDto> searchUserDtoToShowScreenUserDto(List<SearchUserDto> showScreenUserDtos) {
        var userDtoList = new ArrayList<ShowScreenUserDto>();

        for (SearchUserDto searchUserDto : showScreenUserDtos) {
            var imagePath = ApiConfig.AVATAR_PATH + "/" + searchUserDto.imagePath();
            ShowScreenUserDto user = null;
            try {
                user = ShowScreenUserDto.builder()
                        .username(searchUserDto.username())
                        .image(new Image(imagePath, true))
                        .build();

            } catch (IllegalArgumentException e) {
                user = ShowScreenUserDto.builder()
                        .username(searchUserDto.username())
                        .image(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/ua/rupert/messenger/icons/basic-user-icon.png"))))
                        .build();
            }
            userDtoList.add(user);
        }

        return userDtoList;
    }

}

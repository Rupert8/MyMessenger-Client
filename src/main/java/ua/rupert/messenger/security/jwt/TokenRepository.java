package ua.rupert.messenger.security.jwt;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;
import ua.rupert.messenger.dto.UserDto;
import ua.rupert.messenger.utils.config.storage.StorageConfig;

import java.io.File;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TokenRepository {
    @Getter
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final File tokenStorage = StorageConfig.getStoragePath().toFile();

    @Getter
    @Setter
    private static UserDto userDto;


    public void saveTokens(TokenStorage token) {
        try {
            if(!tokenStorage.getParentFile().exists()){
                tokenStorage.getParentFile().mkdirs();
            }
            objectMapper.writeValue(tokenStorage, token);
            log.info("Token saved successfully in path: " + tokenStorage.getAbsolutePath());
        }catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    public TokenStorage loadTokens() {
        try {
            if(tokenStorage.exists()){
                return objectMapper.readValue(tokenStorage, TokenStorage.class);
            }
        }catch (Exception e) {
            log.error(e.getMessage(), e);
        }

        return null;
    }

    public void clearTokens() {
        if(tokenStorage.exists()){
            tokenStorage.delete();
        }
    }

    public static class TokenRepositoryHelper {
        private static final TokenRepository INSTANCE = new TokenRepository();

        public static TokenRepository getInstance() {
            return TokenRepositoryHelper.INSTANCE;
        }
    }

}

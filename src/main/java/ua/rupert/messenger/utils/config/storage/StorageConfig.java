package ua.rupert.messenger.utils.config.storage;

import java.nio.file.Path;
import java.nio.file.Paths;

public class StorageConfig {
    public static Path getStoragePath() {
        String userHome = System.getProperty("user.home");
        return Paths.get(userHome,".mychat", "tokens.json");
    }
}

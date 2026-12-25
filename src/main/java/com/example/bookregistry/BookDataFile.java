package com.example.bookregistry;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Strict parsing and atomic replacement; never overwrite an unreadable registry. */
final class BookDataFile {
    private BookDataFile() {}

    static YamlConfiguration load(Path path) throws IOException, InvalidConfigurationException {
        YamlConfiguration config = new YamlConfiguration();
        if (Files.notExists(path)) {
            config.createSection("books");
            save(path, config);
        } else {
            config.load(path.toFile());
            if (!config.isConfigurationSection("books")) {
                throw new InvalidConfigurationException("books must be a mapping");
            }
        }
        return config;
    }

    static void save(Path path, YamlConfiguration config) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, ".books-", ".yml");
        try {
            config.save(temp.toFile());
            Files.move(temp, path.toAbsolutePath(), StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}

package com.example.bookregistry;

import org.bukkit.configuration.InvalidConfigurationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookDataFileTest {
    @TempDir Path dir;

    @Test void malformedYamlIsNotOverwritten() throws IOException {
        Path path = dir.resolve("books.yml");
        byte[] original = "books: [broken".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        Files.write(path, original);
        assertThrows(InvalidConfigurationException.class, () -> BookDataFile.load(path));
        assertArrayEquals(original, Files.readAllBytes(path));
    }

    @Test void invalidRootIsNotOverwritten() throws IOException {
        Path path = dir.resolve("books.yml");
        Files.writeString(path, "books: scalar\n");
        assertThrows(InvalidConfigurationException.class, () -> BookDataFile.load(path));
        assertEquals("books: scalar\n", Files.readString(path));
    }

    @Test void roundTripPreservesPagesAndEmptyRegistry() throws Exception {
        Path path = dir.resolve("books.yml");
        var config = BookDataFile.load(path);
        assertTrue(BookDataFile.load(path).isConfigurationSection("books"));
        config.set("books.test.title", "日本語");
        var pages = List.of("§a色\n改行", "quoted: text");
        config.set("books.test.pages", pages);
        BookDataFile.save(path, config);
        assertEquals(pages, BookDataFile.load(path).getStringList("books.test.pages"));
        config.set("books.test", null);
        BookDataFile.save(path, config);
        assertTrue(BookDataFile.load(path).isConfigurationSection("books"));
    }

    @Test void failedReplacementPreservesDestinationAndCleansTemporaryFile() throws Exception {
        Path path = dir.resolve("books.yml");
        Files.createDirectory(path);
        Files.writeString(path.resolve("original"), "untouched");
        var config = new org.bukkit.configuration.file.YamlConfiguration();
        config.createSection("books");
        assertThrows(IOException.class, () -> BookDataFile.save(path, config));
        assertEquals("untouched", Files.readString(path.resolve("original")));
        try (var entries = Files.list(dir)) {
            assertEquals(List.of(path), entries.toList());
        }
    }
}

package com.example.bookregistry;

import com.example.bookregistry.model.StoredBook;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * books.ymlへの保存・読み込みと、本アイテムの復元を担当します。
 *
 * Bukkitのコマンド処理は通常メインスレッド上で動作しますが、
 * 誤って複数箇所から呼ばれてもデータが競合しにくいよう各操作をsynchronizedにしています。
 */
public final class BookManager {

    public enum SaveResult {
        CREATED,
        OVERWRITTEN,
        FAILED
    }

    private static final String ROOT = "books";

    private final BookRegistryPlugin plugin;
    private final File booksFile;
    private YamlConfiguration booksConfig;

    public BookManager(BookRegistryPlugin plugin) {
        this.plugin = plugin;
        this.booksFile = new File(plugin.getDataFolder(), "books.yml");
        load();
    }

    /**
     * データフォルダーとbooks.ymlを準備して読み込みます。
     */
    public synchronized void load() {
        try {
            booksConfig = BookDataFile.load(booksFile.toPath());
        } catch (IOException | InvalidConfigurationException exception) {
            throw new IllegalStateException("books.ymlの読み込みに失敗しました。元のファイルは変更しません。", exception);
        }
    }

    /**
     * 本を新規保存、または同名データへ上書きします。
     */
    public synchronized SaveResult saveBook(String requestedName, BookMeta meta) {
        String title = meta.getTitle();
        String author = meta.getAuthor();

        if (!isValidBookName(requestedName) || title == null || author == null) {
            return SaveResult.FAILED;
        }

        // 大文字・小文字だけが異なる同名キーは同じ本として扱います。
        String existingName = findStoredName(requestedName).orElse(null);
        String storedName = existingName != null ? existingName : requestedName;
        String path = ROOT + "." + storedName;

        if (!saveChange(candidate -> {
            candidate.set(path + ".title", title);
            candidate.set(path + ".author", author);
            candidate.set(path + ".pages", new ArrayList<>(meta.getPages()));
        })) {
            return SaveResult.FAILED;
        }

        return existingName == null ? SaveResult.CREATED : SaveResult.OVERWRITTEN;
    }

    /**
     * 登録名に対応する本をWRITTEN_BOOKとして完全に組み立てます。
     */
    public synchronized Optional<ItemStack> createBookItem(String requestedName) {
        Optional<StoredBook> storedBook = getStoredBook(requestedName);
        if (storedBook.isEmpty()) {
            return Optional.empty();
        }

        StoredBook data = storedBook.get();
        ItemStack item = new ItemStack(Material.WRITTEN_BOOK, 1);

        if (!(item.getItemMeta() instanceof BookMeta meta)) {
            plugin.getLogger().severe("WRITTEN_BOOKからBookMetaを取得できませんでした。");
            return Optional.empty();
        }

        meta.setTitle(data.title());
        meta.setAuthor(data.author());
        meta.setPages(new ArrayList<>(data.pages()));
        item.setItemMeta(meta);

        return Optional.of(item);
    }

    /**
     * 保存されている本データを読み取ります。
     */
    public synchronized Optional<StoredBook> getStoredBook(String requestedName) {
        Optional<String> storedName = findStoredName(requestedName);
        if (storedName.isEmpty()) {
            return Optional.empty();
        }

        String path = ROOT + "." + storedName.get();
        String title = booksConfig.getString(path + ".title");
        String author = booksConfig.getString(path + ".author");
        List<String> pages = booksConfig.getStringList(path + ".pages");

        // 必須項目が欠けている破損データは配布しません。
        if (title == null || author == null || !booksConfig.isList(path + ".pages")) {
            plugin.getLogger().warning("本データが破損しています: " + storedName.get());
            return Optional.empty();
        }

        return Optional.of(new StoredBook(title, author, pages));
    }

    /**
     * 指定された登録名の本を削除します。
     */
    public synchronized boolean removeBook(String requestedName) {
        Optional<String> storedName = findStoredName(requestedName);
        if (storedName.isEmpty()) {
            return false;
        }

        return saveChange(candidate -> candidate.set(ROOT + "." + storedName.get(), null));
    }

    /**
     * 登録名一覧を大文字・小文字を無視して並べ替えて返します。
     */
    public synchronized List<String> getBookNames() {
        ConfigurationSection section = booksConfig.getConfigurationSection(ROOT);
        if (section == null) {
            return Collections.emptyList();
        }

        List<String> names = new ArrayList<>(section.getKeys(false));
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return Collections.unmodifiableList(names);
    }

    /**
     * YAMLのパス区切り「.」による破損を避けつつ、日本語名も許可します。
     */
    public boolean isValidBookName(String name) {
        if (name == null || name.isBlank() || name.length() > 64) {
            return false;
        }

        // Unicodeの文字・数字、および _ - のみ使用可能です。
        return name.matches("[\\p{L}\\p{N}_-]+");
    }

    private Optional<String> findStoredName(String requestedName) {
        if (requestedName == null) {
            return Optional.empty();
        }

        String normalized = requestedName.toLowerCase(Locale.ROOT);
        return getBookNames().stream()
                .filter(name -> name.toLowerCase(Locale.ROOT).equals(normalized))
                .findFirst();
    }

    private boolean saveChange(java.util.function.Consumer<YamlConfiguration> change) {
        try {
            YamlConfiguration candidate = new YamlConfiguration();
            candidate.loadFromString(booksConfig.saveToString());
            change.accept(candidate);
            BookDataFile.save(booksFile.toPath(), candidate);
            booksConfig = candidate;
            return true;
        } catch (IOException | InvalidConfigurationException exception) {
            plugin.getLogger().log(java.util.logging.Level.SEVERE, "books.ymlの保存に失敗しました。", exception);
            return false;
        }
    }
}

package com.example.bookregistry;

import com.example.bookregistry.command.BookGiveCommand;
import com.example.bookregistry.command.BookListCommand;
import com.example.bookregistry.command.BookRegisterCommand;
import com.example.bookregistry.command.BookRemoveCommand;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * プラグインのエントリーポイントです。
 */
public final class BookRegistryPlugin extends JavaPlugin {

    private BookManager bookManager;

    @Override
    public void onEnable() {
        try {
            bookManager = new BookManager(this);
        } catch (IllegalStateException exception) {
            getLogger().log(java.util.logging.Level.SEVERE, exception.getMessage(), exception);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        registerCommand("bookregister", new BookRegisterCommand(bookManager));
        registerCommand("bookgive", new BookGiveCommand(bookManager));
        registerCommand("booklist", new BookListCommand(bookManager));
        registerCommand("bookremove", new BookRemoveCommand(bookManager));

        getLogger().info("BookRegistryが有効になりました。登録済み: "
                + bookManager.getBookNames().size() + "冊");
    }

    @Override
    public void onDisable() {
        getLogger().info("BookRegistryが無効になりました。");
    }

    private void registerCommand(String name, CommandExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            throw new IllegalStateException("plugin.ymlにコマンドがありません: " + name);
        }

        command.setExecutor(executor);
        if (executor instanceof TabCompleter completer) {
            command.setTabCompleter(completer);
        }
    }
}

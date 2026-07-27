package com.example.bookregistry.command;

import com.example.bookregistry.BookManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.List;

/**
 * /booklist
 */
public final class BookListCommand implements CommandExecutor {

    private final BookManager bookManager;

    public BookListCommand(BookManager bookManager) {
        this.bookManager = bookManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!CommandAccess.isAdministrativeSender(sender)) {
            sender.sendMessage(ChatColor.RED + "このコマンドはOPのみ実行できます。");
            return true;
        }

        if (args.length != 0) {
            sender.sendMessage(ChatColor.RED + "使用方法: /booklist");
            return true;
        }

        List<String> names = bookManager.getBookNames();
        if (names.isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "登録されている本はありません。");
            return true;
        }

        sender.sendMessage(ChatColor.GOLD + "登録済みの本（" + names.size() + "冊）:");
        sender.sendMessage(ChatColor.WHITE + String.join(ChatColor.GRAY + ", " + ChatColor.WHITE, names));
        return true;
    }
}

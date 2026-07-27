package com.example.bookregistry.command;

import com.example.bookregistry.BookManager;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * /bookremove <名前>
 */
public final class BookRemoveCommand implements TabExecutor {

    private final BookManager bookManager;

    public BookRemoveCommand(BookManager bookManager) {
        this.bookManager = bookManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!CommandAccess.isAdministrativeSender(sender)) {
            sender.sendMessage(ChatColor.RED + "このコマンドはOPのみ実行できます。");
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(ChatColor.RED + "使用方法: /bookremove <名前>");
            return true;
        }

        if (!bookManager.removeBook(args[0])) {
            sender.sendMessage(ChatColor.RED + "登録名「" + args[0] + "」の本が見つからないか、削除に失敗しました。");
            return true;
        }

        sender.sendMessage(ChatColor.GREEN + "本「" + args[0] + "」を削除しました。");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!CommandAccess.isAdministrativeSender(sender) || args.length != 1) {
            return Collections.emptyList();
        }

        String lower = args[0].toLowerCase(Locale.ROOT);
        return bookManager.getBookNames().stream()
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(lower))
                .toList();
    }
}

package com.example.bookregistry.command;

import com.example.bookregistry.BookManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * /bookgive <プレイヤー名|@p> <名前>
 *
 * コマンドブロックから@pを指定した場合は、コマンドブロックを基準に
 * Minecraft標準セレクターで最寄りのプレイヤーを取得します。
 */
public final class BookGiveCommand implements TabExecutor {

    private final BookManager bookManager;

    public BookGiveCommand(BookManager bookManager) {
        this.bookManager = bookManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!CommandAccess.isAdministrativeSender(sender)) {
            sender.sendMessage(ChatColor.RED + "このコマンドはOPのみ実行できます。");
            return true;
        }

        if (args.length != 2) {
            sender.sendMessage(ChatColor.RED + "使用方法: /bookgive <プレイヤー名|@p> <名前>");
            return true;
        }

        Player target = resolvePlayer(sender, args[0]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "対象プレイヤーがオンラインではないか、見つかりませんでした。");
            return true;
        }

        Optional<ItemStack> book = bookManager.createBookItem(args[1]);
        if (book.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "登録名「" + args[1] + "」の本が見つかりません。");
            return true;
        }

        // WRITTEN_BOOKは通常スタックしないため、空きスロットが必要です。
        if (target.getInventory().firstEmpty() == -1) {
            sender.sendMessage(ChatColor.RED + target.getName() + "のインベントリに空きがありません。");
            return true;
        }

        target.getInventory().addItem(book.get());
        sender.sendMessage(ChatColor.GREEN + target.getName() + "へ本「" + args[1] + "」を配布しました。");
        target.sendMessage(ChatColor.GOLD + "本「" + args[1] + "」を受け取りました。");
        return true;
    }

    private Player resolvePlayer(CommandSender sender, String targetArgument) {
        if ("@p".equalsIgnoreCase(targetArgument)) {
            try {
                List<Entity> selected = Bukkit.selectEntities(sender, "@p");
                for (Entity entity : selected) {
                    if (entity instanceof Player player && player.isOnline()) {
                        return player;
                    }
                }
                return null;
            } catch (IllegalArgumentException exception) {
                sender.sendMessage(ChatColor.RED + "この実行元から@pを解決できませんでした。");
                return null;
            }
        }

        // 要件外の複数対象セレクターによる誤配布を防ぎます。
        if (targetArgument.startsWith("@")) {
            sender.sendMessage(ChatColor.RED + "使用できるセレクターは@pのみです。");
            return null;
        }

        return Bukkit.getPlayerExact(targetArgument);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!CommandAccess.isAdministrativeSender(sender)) {
            return Collections.emptyList();
        }

        if (args.length == 1) {
            List<String> candidates = new ArrayList<>();
            candidates.add("@p");
            Bukkit.getOnlinePlayers().forEach(player -> candidates.add(player.getName()));
            return filter(candidates, args[0]);
        }

        if (args.length == 2) {
            return filter(bookManager.getBookNames(), args[1]);
        }

        return Collections.emptyList();
    }

    private List<String> filter(List<String> candidates, String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        return candidates.stream()
                .filter(value -> value.toLowerCase(Locale.ROOT).startsWith(lower))
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}

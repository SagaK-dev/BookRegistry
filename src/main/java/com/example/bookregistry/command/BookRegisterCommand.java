package com.example.bookregistry.command;

import com.example.bookregistry.BookManager;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

/**
 * /bookregister <名前>
 */
public final class BookRegisterCommand implements CommandExecutor {

    private final BookManager bookManager;

    public BookRegisterCommand(BookManager bookManager) {
        this.bookManager = bookManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "このコマンドはゲーム内のOPプレイヤーのみ実行できます。");
            return true;
        }

        if (!player.isOp()) {
            player.sendMessage(ChatColor.RED + "このコマンドはOPのみ実行できます。");
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(ChatColor.RED + "使用方法: /bookregister <名前>");
            return true;
        }

        String name = args[0];
        if (!bookManager.isValidBookName(name)) {
            player.sendMessage(ChatColor.RED
                    + "本の名前には、文字・数字・アンダーバー・ハイフンのみ使用できます（最大64文字）。");
            return true;
        }

        ItemStack heldItem = player.getInventory().getItemInMainHand();
        if (heldItem == null || heldItem.getType() != Material.WRITTEN_BOOK) {
            player.sendMessage(ChatColor.RED + "メインハンドに署名済みの本を持ってください。");
            return true;
        }

        if (!(heldItem.getItemMeta() instanceof BookMeta meta)) {
            player.sendMessage(ChatColor.RED + "本のデータを読み取れませんでした。");
            return true;
        }

        if (meta.getTitle() == null || meta.getAuthor() == null) {
            player.sendMessage(ChatColor.RED + "タイトルまたは著者が設定されていないため登録できません。");
            return true;
        }

        BookManager.SaveResult result = bookManager.saveBook(name, meta);
        switch (result) {
            case CREATED -> player.sendMessage(ChatColor.GREEN + "本「" + name + "」を登録しました。");
            case OVERWRITTEN -> player.sendMessage(ChatColor.YELLOW
                    + "同じ名前の本が登録済みだったため、内容を上書きしました: " + name);
            case FAILED -> player.sendMessage(ChatColor.RED + "本の保存に失敗しました。コンソールログを確認してください。");
        }

        return true;
    }
}

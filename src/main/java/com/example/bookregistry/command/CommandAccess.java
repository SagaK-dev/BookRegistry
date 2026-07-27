package com.example.bookregistry.command;

import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

/**
 * 管理コマンドの実行元を判定する共通処理です。
 */
final class CommandAccess {

    private CommandAccess() {
    }

    static boolean isAdministrativeSender(CommandSender sender) {
        // プレイヤーからの実行はOPのみ許可します。
        if (sender instanceof Player player) {
            return player.isOp();
        }

        // コンソールとコマンドブロックはサーバー管理実行元として許可します。
        return sender instanceof ConsoleCommandSender || sender instanceof BlockCommandSender;
    }
}

package com.yixu.Util.Command;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class CommandUtil {

    public static void executeCommandBySender(Player player, String command) {

        String[] commandParts = command.split(":", 2);

        String commandType = commandParts[0].trim();
        String executeCommand = PlaceholderAPI.setPlaceholders(player, commandParts[1].trim());

        switch (commandType.toLowerCase()) {
            case "player":
                player.performCommand(executeCommand);
                break;

            case "console":
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), executeCommand);
                break;

            default:
                player.sendMessage("&c这个命令是一个非法的命令执行者 " + command);
        }

    }

}

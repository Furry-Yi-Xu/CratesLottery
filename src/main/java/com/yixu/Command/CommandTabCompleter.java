package com.yixu.Command;

import com.yixu.CratesLottery;
import com.yixu.Manager.Lottery.LotteryManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.IntStream;

public class CommandTabCompleter implements TabCompleter {

    private final List<String> SUB_COMMANDS = Arrays.asList(
            "reload",
            "lottery",
            ""

    );

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> suggestions = new ArrayList<>();

        // === 子命令列表 ===
        Map<String, BiFunction<CommandSender, String[], List<String>>> subCommands = new HashMap<>();

        subCommands.put("lottery", (s, a) -> {
            if (a.length == 2) {
                // 玩家名补全
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase().startsWith(a[1].toLowerCase()))
                        .toList();
            } else if (a.length == 3) {
                // 奖池ID补全
                LotteryManager manager = CratesLottery.getInstance().getLotteryManager();
                return manager.getLotteryPoolMap().keySet().stream()
                        .filter(pool -> pool.toLowerCase().startsWith(a[2].toLowerCase()))
                        .toList();
            } else if (a.length == 4) {
                // 抽奖次数补全
                return IntStream.rangeClosed(1, 10)
                        .mapToObj(String::valueOf)
                        .filter(num -> num.startsWith(a[3]))
                        .toList();
            }
            return List.of();
        });

        subCommands.put("reload", (s, a) -> List.of()); // reload 没有额外参数

        subCommands.put("set", (s, a) -> {
            if (a.length == 2) {
                // 玩家名补全
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase().startsWith(a[1].toLowerCase()))
                        .toList();
            } else if (a.length == 3) {
                // 奖池ID补全
                LotteryManager manager = CratesLottery.getInstance().getLotteryManager();
                return manager.getLotteryPoolMap().keySet().stream()
                        .filter(pool -> pool.toLowerCase().startsWith(a[2].toLowerCase()))
                        .toList();
            } else if (a.length == 4) {
                // 抽奖次数补全
                return IntStream.rangeClosed(1, 10)
                        .mapToObj(String::valueOf)
                        .filter(num -> num.startsWith(a[3]))
                        .toList();
            }
            return List.of();
        });

        subCommands.put("reset", (s, a) -> {
            if (a.length == 2) {
                // 玩家名补全
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase().startsWith(a[1].toLowerCase()))
                        .toList();
            } else if (a.length == 3) {
                // 奖池ID补全
                LotteryManager manager = CratesLottery.getInstance().getLotteryManager();
                return manager.getLotteryPoolMap().keySet().stream()
                        .filter(pool -> pool.toLowerCase().startsWith(a[2].toLowerCase()))
                        .toList();
            }
            return List.of();
        });

        subCommands.put("flag", (s, a) -> {
            if (a.length == 2) {
                // 玩家名补全
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase().startsWith(a[1].toLowerCase()))
                        .toList();
            } else if (a.length == 3) {
                // 奖池ID补全
                LotteryManager manager = CratesLottery.getInstance().getLotteryManager();
                return manager.getLotteryPoolMap().keySet().stream()
                        .filter(pool -> pool.toLowerCase().startsWith(a[2].toLowerCase()))
                        .toList();
            }
            return List.of();
        });

        // === 顶层指令补全 ===
        if (args.length == 1) {
            return subCommands.keySet().stream()
                    .filter(sub -> sub.startsWith(args[0].toLowerCase()))
                    .sorted()
                    .toList();
        }

        // === 子命令参数补全 ===
        BiFunction<CommandSender, String[], List<String>> tabLogic = subCommands.get(args[0].toLowerCase());
        if (tabLogic != null) {
            return tabLogic.apply(sender, args);
        }

        return suggestions;
    }
}

package com.yixu.Command.SubCommand;


import com.yixu.CratesLottery;
import com.yixu.Hanlder.Lottery.LotteryItemHandler;
import com.yixu.Manager.Config.ServerFileConfigManager;
import com.yixu.Manager.Lottery.LotteryManager;
import com.yixu.Model.Lottery.LotteryItem;
import com.yixu.Util.Database.Lottery.LotteryDatabaseOperation;
import com.yixu.Util.Message.MessageUtil;
import com.yixu.Util.Number.CheckNumber;
import com.yixu.Util.Thread.ServerThreadUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;

public class SubCommand {

    public void reloadConfig(CommandSender sender) {
        ServerFileConfigManager configManager = CratesLottery.getInstance().getConfigManager();
        LotteryManager lotteryManager = CratesLottery.getInstance().getLotteryManager();

        configManager.reloadAllConfigs();
        lotteryManager.reloadAllCache();

        MessageUtil.sendMessage(sender, "Command.Succeed-Reload");
    }

    public void lotteryItem(CommandSender sender, String playerName, String poolName, String lotteryNumber) {

        Player player = Bukkit.getPlayer(playerName);

        boolean isValid = checkArgsIsValid(sender, playerName, poolName, lotteryNumber, player);

        if (!isValid) {
            return;
        }

        LotteryItemHandler lotteryItemHandler = new LotteryItemHandler();

        lotteryItemHandler.lotteryItem(player,poolName, Integer.parseInt(lotteryNumber));

    }

    public void setPlayerLotteryByPoolID(CommandSender sender, String playerName, String poolName, String lotteryNumber) {

        Player player = Bukkit.getPlayer(playerName);

        boolean isValid = checkArgsIsValid(sender, playerName, poolName, lotteryNumber, player);

        if (!isValid) {
            return;
        }

        ServerThreadUtil.runAsyncTask(() -> {
            LotteryDatabaseOperation.setLotteryCount(player, poolName, Integer.parseInt(lotteryNumber));
            sender.sendMessage("§c成功设置玩家奖池抽数");
        });

    }

    public void resetPlayerFirstTenLottery(CommandSender sender, String playerName, String poolName) {

        Player player = Bukkit.getPlayer(playerName);

        if (player == null) {
            sender.sendMessage("§c这个玩家不存在！");
            return;
        }

        if (!player.isOnline()) {
            sender.sendMessage("§c对不起，玩家不在线！");
            return;
        }

        CratesLottery cratesLotteryInstance = CratesLottery.getInstance();
        LotteryManager lotteryManager = cratesLotteryInstance.getLotteryManager();

        Map<String, List<LotteryItem>> lotteryPool = lotteryManager.getLotteryPoolMap();

        if (!lotteryPool.containsKey(poolName)) {
            sender.sendMessage("§输入的奖池 " + poolName + " 不存在！");
            return;
        }

        ServerThreadUtil.runAsyncTask(() -> {
            LotteryDatabaseOperation.resetPlayerFirstTenLotteryFlag(player, poolName);
            sender.sendMessage("§c成功重置玩家 " + playerName + " 十连标识！");
        });

    }

    public void resetPlayerAlreadyGetItems(CommandSender sender, String playerName, String poolName) {

        Player player = Bukkit.getPlayer(playerName);

        if (player == null) {
            sender.sendMessage("§c这个玩家不存在！");
            return;
        }

        if (!player.isOnline()) {
            sender.sendMessage("§c对不起，玩家不在线！");
            return;
        }

        CratesLottery cratesLotteryInstance = CratesLottery.getInstance();
        LotteryManager lotteryManager = cratesLotteryInstance.getLotteryManager();

        Map<String, List<LotteryItem>> lotteryPool = lotteryManager.getLotteryPoolMap();

        if (!lotteryPool.containsKey(poolName)) {
            sender.sendMessage("§输入的奖池 " + poolName + " 不存在！");
            return;
        }

        ServerThreadUtil.runAsyncTask(() -> {
            LotteryDatabaseOperation.resetPlayerGetItems(player, poolName);
            sender.sendMessage("§c成功重置玩家 " + playerName + " 池子所有已获得物品！");
        });

    }

    public boolean checkArgsIsValid(CommandSender sender, String playerName, String poolName, String lotteryNumber, Player player) {

        if (player == null) {
            sender.sendMessage("§c这个玩家不存在！");
            return false;
        }

        if (!player.isOnline()) {
            sender.sendMessage("§c对不起，玩家不在线！");
            return false;
        }

        boolean isIntNumber = CheckNumber.isIntNumber(lotteryNumber);

        if (!isIntNumber) {
            sender.sendMessage("§c请输入一个有效抽奖次数！");
            return false;
        }

        CratesLottery cratesLotteryInstance = CratesLottery.getInstance();
        LotteryManager lotteryManager = cratesLotteryInstance.getLotteryManager();

        Map<String, List<LotteryItem>> lotteryPool = lotteryManager.getLotteryPoolMap();

        if (!lotteryPool.containsKey(poolName)) {
            sender.sendMessage("§输入的奖池 " + poolName + " 不存在！");
            return false;
        }

        return true;
    }

}
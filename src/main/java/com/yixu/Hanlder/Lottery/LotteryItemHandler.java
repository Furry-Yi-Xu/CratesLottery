package com.yixu.Hanlder.Lottery;

import com.yixu.CratesLottery;
import com.yixu.Manager.Config.ServerFileConfigManager;
import com.yixu.Manager.Lottery.LotteryManager;
import com.yixu.Model.Lottery.LotteryItem;
import com.yixu.Util.Command.CommandUtil;
import com.yixu.Util.Database.Lottery.LotteryDatabaseOperation;
import com.yixu.Util.Item.ItemStackResolver;
import com.yixu.Util.Lottery.LotteryItemUtil;
import com.yixu.Util.Message.ColorUtil;
import com.yixu.Util.Message.MessageUtil;
import com.yixu.Util.Thread.ServerThreadUtil;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LotteryItemHandler {

    public void lotteryItem(Player player, String poolName, int lotteryNumber) {

        CratesLottery cratesLotteryInstance = CratesLottery.getInstance();

        LotteryManager lotteryManager = cratesLotteryInstance.getLotteryManager();

        Map<String, List<LotteryItem>> lotteryPoolMap = lotteryManager.getLotteryPoolMap();
        Map<String, Map<Integer, String>> poolPityMap = lotteryManager.getPoolPityMap();

        Map<Integer, String> lotteryPity = poolPityMap.get(poolName);
        List<LotteryItem> lotteryItems = lotteryPoolMap.get(poolName);

        FileConfiguration poolConfig = cratesLotteryInstance.getConfigManager().getConfig("pool.yml");
        FileConfiguration messageConfig = cratesLotteryInstance.getConfigManager().getConfig("message.yml");

        int resetPool = poolConfig.getInt("Pools." + poolName + ".Reset_Pool");
        boolean isEnabledFirstTenLottery = poolConfig.getBoolean("Pools." + poolName + ".First_Ten_Lottery");
        List<String> stringList = poolConfig.getStringList("Pools." + poolName + ".First_Ten_Rarity_Item");

        ServerThreadUtil.runAsyncTask(() -> {

            boolean firstTenLotteryFlag = LotteryDatabaseOperation.getFirstTenLottery(player, poolName);
            int lotteryCurrentCount = LotteryDatabaseOperation.getPlayerLotteryCount(player, poolName);

            boolean shouldSetFirstTen = !firstTenLotteryFlag && isEnabledFirstTenLottery && (lotteryCurrentCount + lotteryNumber) >= 10;

            Set<String> ownedItems = LotteryDatabaseOperation.getPlayerOwnedItems(player, poolName);
            Set<String> updatedItems = new HashSet<>(ownedItems);

            ServerThreadUtil.runSyncTask(() -> {
                for (int i = 1; i <= lotteryNumber; i++) {

                    int lotteryNewCount = lotteryCurrentCount + i;
                    LotteryItem lotteryItem;

                    if (!firstTenLotteryFlag && isEnabledFirstTenLottery && lotteryNewCount == 10) {
                        Set<String> raritySet = new HashSet<>(stringList);
                        lotteryItem = LotteryItemUtil.lotteryItemByRarity(lotteryItems, raritySet);
                    } else if (lotteryPity.containsKey(lotteryNewCount)) {
                        String rarity = lotteryPity.get(lotteryNewCount);
                        lotteryItem = LotteryItemUtil.lotteryItemByRarity(lotteryItems, Set.of(rarity));
                    } else {
                        lotteryItem = LotteryItemUtil.lotteryItem(lotteryItems);
                    }

                    if (lotteryItem == null) {
                        player.sendMessage("§c抽奖出现问题：没有匹配到对应等级物品！");
                        continue;
                    }

                    String itemId = lotteryItem.getItem();
                    String itemDisplayName = ItemStackResolver.getItemDisplayName(itemId);

                    if (!updatedItems.contains(itemId)) {

                        updatedItems.add(itemId);

                        int randomNumber = lotteryItem.getRandomNumber();
                        String itemName = ItemStackResolver.splitItemNamespaceID(lotteryItem.getItem());

                        for (String cmd : lotteryItem.getCommands()) {
                            String parsedCmd = cmd
                                    .replace("%Item%", itemName)
                                    .replace("%Number%", String.valueOf(randomNumber));

                            CommandUtil.executeCommandBySender(player, parsedCmd);
                        }

                        String rawMessage = PlaceholderAPI.setPlaceholders(player, messageConfig.getString("Lottery.Lottery-New-Item"));
                        String finalMessage = rawMessage
                                .replaceAll("%Prefix%", lotteryItem.getPrefix())
                                .replaceAll("%Item%", itemDisplayName);

                        player.sendMessage(ColorUtil.colorMessage(finalMessage));

                    } else {

                        String itemRarity = lotteryItem.getRarity();

                        List<Map<?, ?>> rewardList = poolConfig.getMapList("Pools." + poolName + ".Repeat." + itemRarity);
                        Map<?, ?> rewardData = rewardList.get(0);

                        String repeatCommand = (String) rewardData.get("Command");
                        int repeatNumber = (int) rewardData.get("Number");

                        String finalCommand = repeatCommand.replaceAll("%Number%", String.valueOf(repeatNumber));

                        CommandUtil.executeCommandBySender(player, finalCommand);

                        String rawMessage = PlaceholderAPI.setPlaceholders(player, messageConfig.getString("Lottery.Lottery-Already-Get-Item"));
                        String finalMessage = rawMessage
                                .replaceAll("%Prefix%", lotteryItem.getPrefix())
                                .replaceAll("%Item%", itemDisplayName)
                                .replaceAll("%Amount%", String.valueOf(repeatNumber));

                        player.sendMessage(ColorUtil.colorMessage(finalMessage));
                    }
                }
                ServerThreadUtil.runAsyncTask(() -> {
                    int newCount = (lotteryCurrentCount + lotteryNumber) % resetPool;

                    LotteryDatabaseOperation.setLotteryCount(player, poolName, newCount);

                    if (shouldSetFirstTen) {
                        LotteryDatabaseOperation.setFirstTenLottery(player, poolName, true);
                    }

                    LotteryDatabaseOperation.updatePlayerOwnedItems(player, poolName, updatedItems);

                });
            });
        });
    }
}

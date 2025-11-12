package com.yixu.Manager.Lottery;

import com.yixu.CratesLottery;
import com.yixu.Manager.Config.ServerFileConfigManager;
import com.yixu.Model.Lottery.LotteryItem;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LotteryManager {

    private final JavaPlugin plugin;

    private final Map<String, Map<Integer, String>> poolPityMap = new HashMap<>();

    private final Map<String, List<LotteryItem>> lotteryPoolMap = new HashMap<>();

    public LotteryManager(JavaPlugin plugin) {
        this.plugin = plugin;
        cacheLotteryPoolsData();
    }

    public void cacheLotteryPoolsData() {

        ServerFileConfigManager configManager = CratesLottery.getInstance().getConfigManager();
        FileConfiguration poolConfig = configManager.getConfig("pool.yml");

        ConfigurationSection poolsSection = poolConfig.getConfigurationSection("Pools");

        for (String poolId : poolsSection.getKeys(false)) {
            Map<Integer, String> pityMap = new HashMap<>();
            ConfigurationSection pitySection = poolsSection.getConfigurationSection(poolId + ".Pity");
            for (String key : pitySection.getKeys(false)) {
                int drawCount = Integer.parseInt(key);
                String rarity = pitySection.getString(key);
                pityMap.put(drawCount, rarity);
            }
            poolPityMap.put(poolId, pityMap);
        }

        for (String poolId : poolsSection.getKeys(false)) {

            ConfigurationSection poolSection = poolsSection.getConfigurationSection(poolId);

            if (poolSection == null) {
                continue;
            }

            List<Map<?, ?>> itemsList = poolSection.getMapList("Items");
            List<LotteryItem> itemList = new ArrayList<>();

            for (Map<?, ?> itemData : itemsList) {
                String item = (String) itemData.get("Item");
                String rarity = (String) itemData.get("Rarity");
                String prefix = (String) itemData.get("Prefix");
                double chance = ((Number) itemData.get("Chance")).doubleValue();

                // --- 处理命令 ---
                Object commandObj = itemData.get("Command");
                List<String> commands = new ArrayList<>();
                if (commandObj instanceof List<?>) {
                    for (Object cmd : (List<?>) commandObj) {
                        commands.add(String.valueOf(cmd));
                    }
                } else if (commandObj instanceof String) {
                    commands.add((String) commandObj);
                }

                // --- 处理数量 ---
                int minNumber;
                int maxNumber;
                Object numberObj = itemData.get("Number");
                if (numberObj instanceof String) {
                    String numberValue = (String) numberObj;
                    if (numberValue.contains("-")) {
                        String[] parts = numberValue.split("-");
                        minNumber = Integer.parseInt(parts[0].trim());
                        maxNumber = Integer.parseInt(parts[1].trim());
                    } else {
                        minNumber = maxNumber = Integer.parseInt(numberValue.trim());
                    }
                } else if (numberObj instanceof Number) {
                    minNumber = maxNumber = ((Number) numberObj).intValue();
                } else {
                    minNumber = maxNumber = 1;
                }

                // --- 构造 LotteryItem ---
                LotteryItem lotteryItem = new LotteryItem(
                        item, commands, chance, rarity, minNumber, maxNumber, prefix
                );

                itemList.add(lotteryItem);
            }

            lotteryPoolMap.put(poolId, itemList);


        }
    }

    public Map<String, List<LotteryItem>> getLotteryPoolMap() {
        return lotteryPoolMap;
    }

    public Map<String, Map<Integer, String>> getPoolPityMap() {
        return poolPityMap;
    }

    public void reloadAllCache() {
        lotteryPoolMap.clear();
        poolPityMap.clear();
        cacheLotteryPoolsData();
    }

}

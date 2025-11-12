package com.yixu.Util.Lottery;

import com.yixu.Model.Lottery.LotteryItem;

import java.util.*;

public class LotteryItemUtil {

    private static final Random random = new Random();

    public static LotteryItem lotteryItem(List<LotteryItem> items) {
        if (items == null || items.isEmpty()) return null;

        // 计算总权重
        double totalWeight = 0.0;
        for (LotteryItem item : items) {
            totalWeight += item.getChance();
        }

        if (totalWeight <= 0) return null;

        // 随机一个值
        double r = random.nextDouble() * totalWeight;
        double cumulative = 0.0;

        // 遍历列表找到抽中的物品
        for (LotteryItem item : items) {
            cumulative += item.getChance();
            if (r <= cumulative) {
                return item;
            }
        }

        // 万一循环结束没找到（理论上不会），返回最后一个
        return items.get(items.size() - 1);
    }

    public static LotteryItem lotteryItemByRarity(List<LotteryItem> items, Set<String> rarities) {
        if (items == null || items.isEmpty() || rarities == null || rarities.isEmpty()) {
            return null;
        }

        // 过滤指定稀有度的物品
        List<LotteryItem> filteredItems = new ArrayList<>();
        for (LotteryItem item : items) {
            if (rarities.contains(item.getRarity())) {
                filteredItems.add(item);
            }
        }

        if (filteredItems.isEmpty()) return null;

        // 计算总权重
        double totalWeight = 0.0;
        for (LotteryItem item : filteredItems) {
            totalWeight += item.getChance();
        }

        if (totalWeight <= 0) return null;

        // 随机一个值
        double r = Math.random() * totalWeight;
        double cumulative = 0.0;
        for (LotteryItem item : filteredItems) {
            cumulative += item.getChance();
            if (r <= cumulative) return item;
        }

        return filteredItems.get(filteredItems.size() - 1);
    }

}

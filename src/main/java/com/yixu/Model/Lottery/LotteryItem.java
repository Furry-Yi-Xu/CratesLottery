package com.yixu.Model.Lottery;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class LotteryItem {

    // 物品或原始标识
    private final String item;
    // 对应执行的命令（可多条）
    private final List<String> commands;
    // 抽中概率
    private final double chance;
    // 物品稀有度
    private final String rarity;
    // 数量范围
    private final int minNumber;
    private final int maxNumber;
    // 前缀，用于展示
    private final String prefix;

    public LotteryItem(String item, List<String> commands, double chance, String rarity,
                       int minNumber, int maxNumber, String prefix) {
        this.item = item;
        this.commands = commands;
        this.chance = chance;
        this.rarity = rarity;
        this.minNumber = minNumber;
        this.maxNumber = maxNumber;
        this.prefix = prefix;
    }

    public String getItem() {
        return item;
    }

    public List<String> getCommands() {
        return commands;
    }

    public double getChance() {
        return chance;
    }

    public String getRarity() {
        return rarity;
    }

    public int getMinNumber() {
        return minNumber;
    }

    public int getMaxNumber() {
        return maxNumber;
    }

    public String getPrefix() {
        return prefix;
    }

    /** 获取随机数量 */
    public int getRandomNumber() {
        if (minNumber == maxNumber) {
            return minNumber;
        }
        return ThreadLocalRandom.current().nextInt(minNumber, maxNumber + 1);
    }
}

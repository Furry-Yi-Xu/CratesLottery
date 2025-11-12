package com.yixu.Placeholder.Lottery;

import com.yixu.CratesLottery;
import com.yixu.Util.Database.Lottery.LotteryDatabaseOperation;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LotteryPlaceholder extends PlaceholderExpansion {

    private final CratesLottery plugin;

    public LotteryPlaceholder(CratesLottery plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return CratesLottery.getInstance().getName().toLowerCase();
    }

    @Override
    public @NotNull String getAuthor() {
        return "YiXu";
    }

    @Override
    public @NotNull String getVersion() {
        return CratesLottery.getInstance().getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onPlaceholderRequest(Player player, @NotNull String params) {

        if (player == null) {
            return "";
        }

        if (params.startsWith("lotterycount_")) {
            String poolId = params.substring("lotterycount_".length());
            int count = LotteryDatabaseOperation.getPlayerLotteryCount(player, poolId);
            return String.valueOf(count);
        }

        if (params.startsWith("lotterymax_")) {
            String poolId = params.substring("lotterymax_".length());
            int count = CratesLottery.getInstance().getConfigManager().getConfig("pool.yml").getInt("Pools." + poolId + ".Reset_Pool");
            return String.valueOf(count);
        }

        if (params.startsWith("firsttenlottery_")) {
            String poolId = params.substring("firsttenlottery_".length());
            boolean count = LotteryDatabaseOperation.getFirstTenLottery(player, poolId);
            return String.valueOf(count);
        }

        return null;
    }
}

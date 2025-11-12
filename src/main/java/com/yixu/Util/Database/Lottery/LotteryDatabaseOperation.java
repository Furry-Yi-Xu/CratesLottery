package com.yixu.Util.Database.Lottery;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.yixu.CratesLottery;
import org.bukkit.entity.Player;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class LotteryDatabaseOperation {

    private static final Gson gson = new Gson();

    private static boolean isSQLite() {
        String databaseType = CratesLottery.getInstance().getDatabaseManager().getDatabaseType();
        return databaseType.equalsIgnoreCase("sqlite");
    }

    private static String getUpsertSQL(String table, String column, String updateExpression) {
        // 根据数据库类型生成通用 UPSERT SQL
        if (isSQLite()) {
            return String.format(
                    "INSERT INTO %s (player_uuid, pool_id, %s) VALUES (?, ?, ?) " +
                            "ON CONFLICT(player_uuid, pool_id) DO UPDATE SET %s;",
                    table, column, updateExpression
            );
        } else {
            return String.format(
                    "INSERT INTO %s (player_uuid, pool_id, %s) VALUES (?, ?, ?) " +
                            "ON DUPLICATE KEY UPDATE %s;",
                    table, column, updateExpression
            );
        }
    }

    // ====== lottery_count ======
    public static int getPlayerLotteryCount(Player player, String poolId) {
        String sql = "SELECT lottery_count FROM player_lottery WHERE player_uuid = ? AND pool_id = ?";
        try (var conn = CratesLottery.getInstance().getDatabaseManager().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, player.getUniqueId().toString());
            stmt.setString(2, poolId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("lottery_count");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static void addLotteryCount(Player player, String poolId, int newCount) {
        String sql = getUpsertSQL("player_lottery", "lottery_count",
                isSQLite() ? "lottery_count = lottery_count + excluded.lottery_count" :
                        "lottery_count = lottery_count + VALUES(lottery_count)");

        executeUpdate(sql, player, poolId, newCount);
    }

    public static void setLotteryCount(Player player, String poolId, int newCount) {
        String sql = getUpsertSQL("player_lottery", "lottery_count",
                isSQLite() ? "lottery_count = excluded.lottery_count" :
                        "lottery_count = VALUES(lottery_count)");

        executeUpdate(sql, player, poolId, newCount);
    }

    // ====== first_ten_lottery ======
    public static boolean getFirstTenLottery(Player player, String poolId) {
        String sql = "SELECT first_ten_lottery FROM player_lottery WHERE player_uuid = ? AND pool_id = ?";
        try (var conn = CratesLottery.getInstance().getDatabaseManager().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, player.getUniqueId().toString());
            stmt.setString(2, poolId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("first_ten_lottery") == 1;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void setFirstTenLottery(Player player, String poolId, boolean value) {
        String sql = getUpsertSQL("player_lottery", "first_ten_lottery",
                isSQLite() ? "first_ten_lottery = excluded.first_ten_lottery" :
                        "first_ten_lottery = VALUES(first_ten_lottery)");

        executeUpdate(sql, player, poolId, value ? 1 : 0);
    }

    // ====== item_id (JSON 存储) ======
    public static Set<String> getPlayerOwnedItems(Player player, String poolId) {
        String sql = "SELECT item_id FROM player_lottery WHERE player_uuid = ? AND pool_id = ?";
        Set<String> items = new HashSet<>();

        try (var conn = CratesLottery.getInstance().getDatabaseManager().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, player.getUniqueId().toString());
            stmt.setString(2, poolId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String json = rs.getString("item_id");
                    if (json != null && !json.isEmpty()) {
                        items = gson.fromJson(json, new TypeToken<Set<String>>() {
                        }.getType());
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    public static void updatePlayerOwnedItems(Player player, String poolId, Set<String> newItems) {
        String json = gson.toJson(newItems);

        String sql = getUpsertSQL("player_lottery", "item_id",
                isSQLite() ? "item_id = excluded.item_id" :
                        "item_id = VALUES(item_id)");

        executeUpdate(sql, player, poolId, json);
    }

    public static void resetPlayerGetItems(Player player, String poolId) {
        String sql = "UPDATE player_lottery SET item_id = NULL WHERE player_uuid = ? AND pool_id = ?";
        try (var conn = CratesLottery.getInstance().getDatabaseManager().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, player.getUniqueId().toString());
            stmt.setString(2, poolId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void resetPlayerFirstTenLotteryFlag(Player player, String poolId) {
        String sql = "UPDATE player_lottery SET first_ten_lottery = 0 WHERE player_uuid = ? AND pool_id = ?";
        try (var conn = CratesLottery.getInstance().getDatabaseManager().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, player.getUniqueId().toString());
            stmt.setString(2, poolId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ====== 工具方法统一执行 ======
    private static void executeUpdate(String sql, Player player, String poolId, Object value) {
        try (var conn = CratesLottery.getInstance().getDatabaseManager().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, player.getUniqueId().toString());
            stmt.setString(2, poolId);

            if (value instanceof Integer) {
                stmt.setInt(3, (Integer) value);
            } else if (value instanceof String) {
                stmt.setString(3, (String) value);
            } else {
                stmt.setObject(3, value);
            }

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

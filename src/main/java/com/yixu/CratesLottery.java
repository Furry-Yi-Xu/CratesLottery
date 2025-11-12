package com.yixu;

import com.yixu.Command.CommandTabCompleter;
import com.yixu.Manager.Command.CommandManager;
import com.yixu.Manager.Config.ServerFileConfigManager;
import com.yixu.Manager.Database.DatabaseManager;
import com.yixu.Manager.Event.EventManager;
import com.yixu.Manager.Lottery.LotteryManager;
import com.yixu.Placeholder.Lottery.LotteryPlaceholder;
import com.yixu.Util.Thread.ServerThreadUtil;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.SQLException;

public final class CratesLottery extends JavaPlugin {

    private static CratesLottery instance;

    private EventManager eventManager;
    private ServerFileConfigManager serverFileConfigManager;
    private LotteryManager lotteryManager;

    private DatabaseManager databaseManager;

    @Override
    public void onEnable() {

        instance = this;

        this.eventManager = new EventManager(this);
        this.serverFileConfigManager = new ServerFileConfigManager(this);
        this.lotteryManager = new LotteryManager(this);

        try {
            this.databaseManager = new DatabaseManager(this);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        new LotteryPlaceholder(this).register();

        ServerThreadUtil.init(this);

        getCommand(getName()).setExecutor(new CommandManager());
        getCommand(getName()).setTabCompleter(new CommandTabCompleter());

    }

    @Override
    public void onDisable() {
        if (this.databaseManager != null) {
            this.databaseManager.onClosed();
        }
    }

    public static CratesLottery getInstance() {
        return instance;
    }

    public EventManager getEventManager() {
        return eventManager;
    }

    public ServerFileConfigManager getConfigManager() {
        return serverFileConfigManager;
    }

    public LotteryManager getLotteryManager() {
        return lotteryManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
}

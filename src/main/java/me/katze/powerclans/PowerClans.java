package me.katze.powerclans;

import co.aikar.commands.PaperCommandManager;
import com.google.common.collect.ImmutableList;
import me.katze.powerclans.command.*;
import me.katze.powerclans.listeners.ChestListener;
import me.katze.powerclans.listeners.DamageListener;
import me.katze.powerclans.listeners.KillListener;
import me.katze.powerclans.manager.DatabaseManager;
import me.katze.powerclans.manager.LevelManager;
import me.katze.powerclans.manager.LogManager;
import me.katze.powerclans.task.InviteClearTask;
import me.katze.powerclans.task.MultiplyingTask;
import me.katze.powerclans.task.cache.ClanCacheTask;
import me.katze.powerclans.task.cache.PvPCacheTask;
import me.katze.powerclans.utility.PlaceholderHook;
import net.milkbowl.vault.economy.Economy;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.logging.Logger;

public final class PowerClans extends JavaPlugin {

    private static PowerClans instance;
    private static final Logger LOGGER = Logger.getLogger("PowerClans");
    private FileConfiguration config;

    private int PLUGIN_ID = 23643;

    private static Economy economy = null;
    private DatabaseManager databaseManager;
    private LevelManager levelManager;
    private LogManager logManager;
    private PaperCommandManager commandManager;

    @Override
    public void onEnable() {
        LOGGER.info("$_$ by: https://t.me/core2k21 $_$");
        if (!setupEconomy()) {
            getLogger().severe("Vault plugin not found!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        instance = this;
        config = getConfig();

        loadMetrics();
        loadConfig();

        loadCommands();
        loadListeners();

        levelManager = new LevelManager();

        databaseManager = new DatabaseManager();
        databaseManager.connect();
        databaseManager.createTable();

        logManager = new LogManager();

        loadPlaceholderAPI();
        loadTasks();
    }

    @Override
    public void onDisable() {
        this.databaseManager.disconnect();
        this.logManager.save();
    }

    public void loadCommands() {
        commandManager = new PaperCommandManager(PowerClans.getInstance());

        commandManager.registerCommand(new ClanHelp());
        commandManager.registerCommand(new ClanCreate());
        commandManager.registerCommand(new ClanChest());
        commandManager.registerCommand(new ClanLeave());
        commandManager.registerCommand(new ClanDelete());
        commandManager.registerCommand(new ClanAccept());
        commandManager.registerCommand(new ClanInvite());
        commandManager.registerCommand(new ClanKick());
        commandManager.registerCommand(new ClanPvP());
        commandManager.registerCommand(new ClanChat());
        commandManager.registerCommand(new ClanBase());
        commandManager.registerCommand(new ClanSetBase());
        commandManager.registerCommand(new ClanBalance());
        commandManager.registerCommand(new ClanDeposit());
        commandManager.registerCommand(new ClanWithdraw());
        commandManager.registerCommand(new ClanInfo());
        commandManager.registerCommand(new ClanMember());
        commandManager.registerCommand(new ClanTop());
        commandManager.registerCommand(new ClanAdmin());
        commandManager.registerCommand(new ClanSetZam());
        commandManager.registerCommand(new ClanRemoveZam());

        commandManager.getCommandCompletions().registerCompletion("powerclans_clans", c -> {
            return ImmutableList.of("загрузка...");
        });
    }

    public void loadListeners() {
        getServer().getPluginManager().registerEvents(new KillListener(), this);
        getServer().getPluginManager().registerEvents(new DamageListener(), this);
        getServer().getPluginManager().registerEvents(new ChestListener(), this);
    }

    public void loadConfig() {
        getConfig().options().copyDefaults(true);
        saveConfig();
    }

    public void loadTasks() {
        //MultiplyingTask.hourlyTask();
        new InviteClearTask().runTaskTimerAsynchronously(this, 72000, 72000);

        if (getConfig().getBoolean("settings.bank.multiplying.enabled")) {
            new MultiplyingTask().runTaskTimer(this,
                    getConfig().getLong("settings.bank.multiplying.delay-seconds") * 20,
                    getConfig().getLong("settings.bank.multiplying.delay-seconds") * 20);
        }

        new PvPCacheTask().runTaskTimerAsynchronously(this, 0L,
                10 * 20);
        new ClanCacheTask().runTaskTimerAsynchronously(this, 0L,
                10 * 20);
    }

    public static PowerClans getInstance() {
        return instance;
    }

    public Economy getEconomy() {
        return economy;
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            LOGGER.info("Hooking Vault...");
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return economy != null;
    }

    public void loadPlaceholderAPI() {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            LOGGER.info("Hooking PlaceholderAPI...");
            new PlaceholderHook(this).register();
        } else {
            LOGGER.warning("Error with hooking PlaceholderAPI!");
        }
    }

    public void loadMetrics() {
        Metrics metrics = new Metrics(this, PLUGIN_ID);
    }

    public LevelManager getLevelManager() {
        return levelManager;
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public DatabaseManager getDatabase() {
        return databaseManager;
    }

    public LogManager getLogManager() {
        return logManager;
    }

    public PaperCommandManager getCommandManager() {
        return commandManager;
    }
}

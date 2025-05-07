package me.katze.powerclans;

import co.aikar.commands.PaperCommandManager;
import com.github.retrooper.packetevents.PacketEvents;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import me.katze.powerclans.command.admin.ClanAdmin;
import me.katze.powerclans.command.balance.ClanBalance;
import me.katze.powerclans.command.balance.ClanDeposit;
import me.katze.powerclans.command.balance.ClanWithdraw;
import me.katze.powerclans.command.base.ClanBase;
import me.katze.powerclans.command.base.ClanDelBase;
import me.katze.powerclans.command.base.ClanSetBase;
import me.katze.powerclans.command.leader.*;
import me.katze.powerclans.command.user.*;
import me.katze.powerclans.listeners.*;
import me.katze.powerclans.listeners.cache.ClanCacheListener;
import me.katze.powerclans.manager.DatabaseManager;
import me.katze.powerclans.manager.InventoryManager;
import me.katze.powerclans.manager.LevelManager;
import me.katze.powerclans.manager.LogManager;
import me.katze.powerclans.packet.EntityEquipmentPacket;
import me.katze.powerclans.task.InviteClearTask;
import me.katze.powerclans.task.MultiplyingTask;
import me.katze.powerclans.task.cache.ClanCacheTask;
import me.katze.powerclans.task.cache.GlowCacheTask;
import me.katze.powerclans.task.cache.PvPCacheTask;
import me.katze.powerclans.utility.PlaceholderHook;
import net.milkbowl.vault.economy.Economy;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;

public final class PowerClans extends JavaPlugin {

    private static PowerClans instance;
    private static final Logger LOGGER = Logger.getLogger("PowerClans");

    private int PLUGIN_ID = 23643;

    private static Economy economy = null;
    private DatabaseManager databaseManager;
    private LevelManager levelManager;
    private LogManager logManager;
    private PaperCommandManager commandManager;
    private InventoryManager inventoryManager;
    private Metrics metrics;

    public String PLACEHOLDER_CLAN_NOT_FOUND = null;
    public String RANK_PLAYER_PREFIX = null;
    public String RANK_ZAM_PREFIX = null;
    public String RANK_OWNER_PREFIX = null;
    public String CHEST_BLOCKED_ITEM = null;
    public String CHEST_TITLE = null;
    public Integer CHEST_SIZE = null;
    public List<String> NAME_BAD_WORDS = new ArrayList<>();
    public List<String> CHAT_BAD_WORDS = new ArrayList<>();
    public List<Material> BLOCKED_ITEMS = new ArrayList<>();
    public List<String> DISABLED_WORLDS = new ArrayList<>();
    public int PROTECTION_KILL_COOLDOWN;
    public boolean PROTECTION_KILL_ENABLED;

    public boolean ENABLED_CLAN_GLOW;

    @Override
    public void onLoad() {
        LOGGER.info("Hooking PacketEvents...");

        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().load();

        ENABLED_CLAN_GLOW = true;

        // загрузка обработчиков пакетов
        PacketEvents.getAPI().getEventManager().registerListener(new EntityEquipmentPacket());
    }

    @Override
    public void onEnable() {
        LOGGER.info("*");
        LOGGER.info(" _              __            ");
        LOGGER.info("|_) _     _  __/   |  _ __  _ ");
        LOGGER.info("|  (_)\\^/(/_ | \\__ | (_|| |_> ");
        LOGGER.info("*");
        LOGGER.info("Мой тг: https://t.me/core2k21");
        LOGGER.info("Telegram канал: https://t.me/tik_boost");
        LOGGER.info("Discord сервер: https://discord.gg/34jJwefxzq");
        LOGGER.info("*");
        if (!setupEconomy()) {
            getLogger().severe("Установте плагин EssentialsX, CMI, или PlayerPoints. Чтобы плагин мог взаемодействовать с экономикой.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        instance = this;

        loadMetrics();
        loadConfig();

        loadCommands();
        loadListeners();

        levelManager = new LevelManager();

        databaseManager = new DatabaseManager();
        databaseManager.connect();
        databaseManager.createTable();
        databaseManager.updateColumns();

        logManager = new LogManager();

        inventoryManager = new InventoryManager();

        loadPlaceholderAPI();
        loadTasks();

        setupConfig();
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            this.databaseManager.disconnect();
        }
        if (logManager != null) {
            this.logManager.save();
        }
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
        commandManager.registerCommand(new ClanSetLeader());
        commandManager.registerCommand(new ClanMembers());
        commandManager.registerCommand(new ClanMenu());
        commandManager.registerCommand(new ClanDelBase());
        commandManager.registerCommand(new ClanSetGlow());

        try {
            commandManager.getLocales().loadYamlLanguageFile("command_lang.yml", Locale.ENGLISH);
        } catch (IOException | InvalidConfigurationException e) {
            e.printStackTrace();
        }
    }

    public void loadListeners() {
        getServer().getPluginManager().registerEvents(new LevelListener(), this);
        getServer().getPluginManager().registerEvents(new DamageListener(), this);
        getServer().getPluginManager().registerEvents(new ChestListener(), this);
        getServer().getPluginManager().registerEvents(new InventoryListener(), this);
        getServer().getPluginManager().registerEvents(new ChatListener(), this);
        getServer().getPluginManager().registerEvents(new QuitListener(), this);
        getServer().getPluginManager().registerEvents(new ClanCacheListener(), this);
    }

    public void loadConfig() {
        getConfig().options().copyDefaults(true);
        saveConfig();

        File langFile = new File(getDataFolder(), "command_lang.yml");

        if (!langFile.exists()) {
            try {
                saveResource("command_lang.yml", false);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void setupConfig() {
        PLACEHOLDER_CLAN_NOT_FOUND = getConfig().getString("settings.placeholders.not-found", "&7Нету");
        RANK_PLAYER_PREFIX = getConfig().getString("settings.ranks.player.prefix");
        RANK_ZAM_PREFIX = getConfig().getString("settings.ranks.zam.prefix");
        RANK_OWNER_PREFIX = getConfig().getString("settings.ranks.owner.prefix");
        NAME_BAD_WORDS = getConfig().getStringList("settings.clan-name.bad-words");
        CHAT_BAD_WORDS = getConfig().getStringList("settings.clan-chat.bad-words");
        CHEST_BLOCKED_ITEM = getConfig().getString("settings.chest.block-item");
        CHEST_TITLE = getConfig().getString("settings.chest.title");
        CHEST_SIZE = getConfig().getInt("settings.chest.size");

        for (String material : getConfig().getStringList("settings.chest.blocked-items")) {
            Material bukkitMaterial = Material.valueOf(material);

            if (bukkitMaterial != null) {
                BLOCKED_ITEMS.add(
                        Material.valueOf(material)
                );
            }
        }

        ENABLED_CLAN_GLOW = getConfig().getBoolean("settings.glow-teammates.enabled");
        DISABLED_WORLDS = getConfig().getStringList("settings.disabled-worlds");
        PROTECTION_KILL_COOLDOWN = getConfig().getInt("settings.levels.protection-kill.cooldown", 60);
        PROTECTION_KILL_ENABLED = getConfig().getBoolean("settings.levels.protection-kill.enabled", true);
    }

    public void loadTasks() {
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
        new GlowCacheTask().runTaskTimerAsynchronously(this, 0L,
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
            return false;
        }

        LOGGER.info("Hooking Vault...");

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
        metrics = new Metrics(this, PLUGIN_ID);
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

    public InventoryManager getInventoryManager() {
        return inventoryManager;
    }
}

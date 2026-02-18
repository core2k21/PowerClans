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
import me.katze.powerclans.manager.DatabaseManager;
import me.katze.powerclans.manager.InventoryManager;
import me.katze.powerclans.manager.LevelManager;
import me.katze.powerclans.manager.LogManager;
import me.katze.powerclans.packet.EntityEquipmentPacket;
import me.katze.powerclans.task.InviteClearTask;
import me.katze.powerclans.task.MultiplyingTask;
import me.katze.powerclans.task.SaveDataTask;
import me.katze.powerclans.utility.PlaceholderHook;
import net.milkbowl.vault.economy.Economy;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.logging.Logger;

public final class PowerClans extends JavaPlugin {

    private static PowerClans instance;
    private static final Logger LOGGER = Logger.getLogger("PowerClans");

    private int PLUGIN_ID_BSTATS = 23643;
    private static final String API_URL = "https://plugins.core2k21.xyz/api/plugin/authorize";
    private static final String PLUGIN_ID = "powerclans";
    private static final String LICENSE_FILE = "license.txt";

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
    public List<String> BLACK_LIST_BLOCKS = new ArrayList<>();
    public int NOTIFY_COOLDOWN = -1;

    @Override
    public void onLoad() {
        LOGGER.info("Hooking PacketEvents...");

        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().load();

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
        LOGGER.info("My tg: https://t.me/core2k21");
        LOGGER.info("Telegram channel: https://t.me/tik_boost");
        LOGGER.info("Discord server: https://discord.gg/34jJwefxzq");
        LOGGER.info("*");
        if (!setupEconomy()) {
            getLogger().severe("Install plugin EssentialsX, CMI, or PlayerPoints with Vault!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        PacketEvents.getAPI().init();

        instance = this;
        checkLicenseOrDisable();

        loadMetrics();
        loadConfig();

        loadCommands();
        loadListeners();

        levelManager = new LevelManager();

        databaseManager = new DatabaseManager();
        databaseManager.connect();
        databaseManager.createTable();
        databaseManager.updateColumns();
        databaseManager.load();

        logManager = new LogManager();

        inventoryManager = new InventoryManager();
        inventoryManager.loadConfig();
        inventoryManager.loadInventories();

        loadPlaceholderAPI();
        loadTasks();

        setupConfig();
    }

    @Override
    public void onDisable() {
        PacketEvents.getAPI().terminate();

        if (databaseManager != null) {
            this.databaseManager.save();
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
        commandManager.registerCommand(new ClanPrefixColor());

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
        getServer().getPluginManager().registerEvents(new CacheGlowListener(), this);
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
        BLACK_LIST_BLOCKS = getConfig().getStringList("settings.levels.block-black-list");
        NOTIFY_COOLDOWN = getConfig().getInt("settings.levels.notify-cooldown", -1);

        BLACK_LIST_BLOCKS.forEach(item -> item.toUpperCase());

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

        DISABLED_WORLDS = getConfig().getStringList("settings.disabled-worlds");
        PROTECTION_KILL_COOLDOWN = getConfig().getInt("settings.levels.protection-kill.cooldown", 60);
        PROTECTION_KILL_ENABLED = getConfig().getBoolean("settings.levels.protection-kill.enabled", true);
    }

    public void loadTasks() {
        new InviteClearTask().runTaskTimerAsynchronously(this, 72000, 72000);
        new SaveDataTask().runTaskTimerAsynchronously(this,
                getConfig().getLong("settings.save-data-delay") * 20,
                getConfig().getLong("settings.save-data-delay") * 20);

        if (getConfig().getBoolean("settings.bank.multiplying.enabled")) {
            new MultiplyingTask().runTaskTimer(this,
                    getConfig().getLong("settings.bank.multiplying.delay-seconds") * 20,
                    getConfig().getLong("settings.bank.multiplying.delay-seconds") * 20);
        }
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
        metrics = new Metrics(this, PLUGIN_ID_BSTATS);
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

    private String loadLicenseKey() {
        try (InputStream input = getResource(LICENSE_FILE)) {
            if (input == null) {
                return "";
            }
            return new String(readAllBytes(input), StandardCharsets.UTF_8).trim();
        } catch (Exception ex) {
            getLogger().warning("Embedded license read error: " + ex.getMessage());
            return "";
        }
    }

    private void checkLicenseOrDisable() {
        String key = loadLicenseKey();

        Bukkit.getScheduler().runTaskAsynchronously(this, () -> {
            String reason = "deny";
            if (key.isEmpty()) {
                reason = "missing_key";
            } else {
                try {
                    HttpURLConnection connection = (HttpURLConnection) new URL(API_URL).openConnection();
                    connection.setRequestMethod("POST");
                    connection.setConnectTimeout(5000);
                    connection.setReadTimeout(8000);
                    connection.setDoOutput(true);
                    connection.setRequestProperty("Content-Type", "application/json");

                    String payload = String.format("{\"pluginId\":\"%s\",\"key\":\"%s\"}", PLUGIN_ID, key);
                    try (OutputStream os = connection.getOutputStream()) {
                        os.write(payload.getBytes(StandardCharsets.UTF_8));
                    }

                    int code = connection.getResponseCode();
                    if (code == 200) {
                        String body = new String(readAllBytes(connection.getInputStream()), StandardCharsets.UTF_8);
                        if (body.contains("\"status\":\"allow\"")) {
                            return;
                        }
                        String tag = "\"reason\":\"";
                        int start = body.indexOf(tag);
                        if (start != -1) {
                            int valueStart = start + tag.length();
                            int end = body.indexOf("\"", valueStart);
                            if (end > valueStart) {
                                reason = body.substring(valueStart, end);
                            }
                        }
                    } else {
                        reason = "http_" + code;
                    }
                } catch (Exception ex) {
                    getLogger().warning("License check error: " + ex.getMessage());
                    reason = "request_error";
                }
            }

            String finalReason = reason;
            Bukkit.getScheduler().runTask(this, () -> {
                getLogger().severe("License check failed: " + finalReason);
                Bukkit.getPluginManager().disablePlugin(this);
                instance = null;
            });
        });
    }

    private static byte[] readAllBytes(InputStream input) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[4096];
        int read;
        while ((read = input.read(data)) != -1) {
            buffer.write(data, 0, read);
        }
        return buffer.toByteArray();
    }
}

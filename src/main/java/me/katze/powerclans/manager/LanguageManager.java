package me.katze.powerclans.manager;

import me.katze.powerclans.PowerClans;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class LanguageManager {
    private final PowerClans plugin;
    private String selectedLanguage;
    private FileConfiguration messagesConfig;
    private FileConfiguration menusConfig;

    public LanguageManager(PowerClans plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        String configuredLanguage = plugin.getConfig().getString("settings.language", "en_us");
        selectedLanguage = configuredLanguage == null ? "en_us" : configuredLanguage.toLowerCase(Locale.ROOT);
        if (!selectedLanguage.equals("ru_ru") && !selectedLanguage.equals("en_us")) {
            plugin.getLogger().warning("Unsupported language '" + configuredLanguage + "', using en_us.");
            selectedLanguage = "en_us";
        }

        messagesConfig = load("messages/messages_" + selectedLanguage + ".yml");
        menusConfig = load("menus/menus_" + selectedLanguage + ".yml");
    }

    private FileConfiguration load(String resourcePath) {
        File file = new File(plugin.getDataFolder(), resourcePath);
        if (!file.exists()) {
            plugin.saveResource(resourcePath, false);
        }
        FileConfiguration configuration = YamlConfiguration.loadConfiguration(file);
        try (InputStream resource = plugin.getResource(resourcePath)) {
            if (resource == null) {
                throw new IllegalStateException("Missing bundled language resource: " + resourcePath);
            }
            configuration.setDefaults(YamlConfiguration.loadConfiguration(
                    new InputStreamReader(resource, StandardCharsets.UTF_8)));
            configuration.options().copyDefaults(true);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Failed to load language resource: " + resourcePath, e);
        }
        return configuration;
    }

    public FileConfiguration getGlobalConfig() {
        return plugin.getConfig();
    }

    public FileConfiguration getMessagesConfig() {
        return messagesConfig;
    }

    public FileConfiguration getMenusConfig() {
        return menusConfig;
    }

    public String getSelectedLanguage() {
        return selectedLanguage;
    }
}

package me.katze.powerclans.manager;

import me.katze.powerclans.PowerClans;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class LogManager {
    private List<String> logsMap = new ArrayList<>();

    private FileConfiguration config;
    private File configFile;

    public LogManager() {
        configFile = new File(PowerClans.getInstance().getDataFolder(), "logs_data.yml");

        if (!configFile.exists()) {
            configFile.getParentFile().mkdirs();
            PowerClans.getInstance().saveResource("logs_data.yml", false);
        }

        config = new YamlConfiguration();
        try {
            config.load(configFile);
        } catch (IOException | InvalidConfigurationException e) {
            e.printStackTrace();
        }

        load();
    }

    public void addLog(String log) {
        String formattedLog = String.format("%1$td.%1$tm %1$tH:%1$tM | %2$s", System.currentTimeMillis(), log);
        logsMap.add(formattedLog);
    }

    public void save() {
        for (int i = 0; i < logsMap.size(); i++) {
            config.set("logs." + i, logsMap.get(i));
        }

        try {
            config.save(configFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() {
        if (config.getConfigurationSection("logs") != null) {
            for (String key : config.getConfigurationSection("logs").getKeys(false)) {
                logsMap.add(config.getString("logs." + key));
            }
        }
    }
}
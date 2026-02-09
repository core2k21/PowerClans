package me.katze.powerclans.holder;

import java.time.LocalTime;
import java.util.HashMap;

public class ProtectionKillHolder {
    public HashMap<String, LocalTime> map;

    public ProtectionKillHolder(HashMap<String, LocalTime> map) {
        this.map = map;
    }

    public ProtectionKillHolder(String clan) {
        this.map.put(clan, LocalTime.now());
    }

    public void addClan(String clan) {
        this.map.put(clan, LocalTime.now());
    }
}

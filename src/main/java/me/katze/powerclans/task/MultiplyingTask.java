package me.katze.powerclans.task;

import me.katze.powerclans.PowerClans;
import me.katze.powerclans.utility.StringUtility;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class MultiplyingTask extends BukkitRunnable {

    @Override
    public void run() {
        for (String clan : PowerClans.getInstance().getDatabase().getClans()) {
            double percent = PowerClans.getInstance().getLevelManager().getMultiplyingPercent(clan);

            int level = PowerClans.getInstance().getLevelManager().getClanLevel(clan);
            int max_balance = PowerClans.getInstance().getLevelManager().getMaxBalance(level);
            int current_balance = PowerClans.getInstance().getDatabase().getClanBalance(clan);

            if (percent != 0) {
                double nBalance = current_balance * (1 + percent / 100);

                if (nBalance > max_balance) {
                    Player player = Bukkit.getPlayer(
                            PowerClans.getInstance().getDatabase().getClanOwner(clan)
                    );

                    if (player != null) {
                        player.sendMessage(StringUtility.getMessage(
                                PowerClans.getInstance().getConfig().getString("messages.multiplying-max-balance-error")
                        ));
                    }
                } else {
                    PowerClans.getInstance().getDatabase().setClanBalance(clan, (int) nBalance);

                    Player player = Bukkit.getPlayer(
                            PowerClans.getInstance().getDatabase().getClanOwner(clan)
                    );

                    if (player != null) {
                        player.sendMessage(StringUtility.getMessage(
                                PowerClans.getInstance().getConfig().getString("messages.multiplying-well")
                                        .replace("{count}", String.valueOf(nBalance - current_balance))
                        ));
                    }
                }
            }
        }
    }
}

package me.katze.powerclans.task;

import me.katze.powerclans.command.leader.ClanInvite;
import org.bukkit.scheduler.BukkitRunnable;

public class InviteClearTask extends BukkitRunnable {

    @Override
    public void run() {
        ClanInvite.inviteMap.clear();
    }
}

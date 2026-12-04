package fr.fuzeblocks.homeplugin.core.tpa;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * The type Tpa request.
 */
public class TpaRequest {
    /**
     * The Sender.
     */
    public final Player sender;
    /**
     * The Target.
     */
    public final Player target;
    /**
     * The Timeout task.
     */
    public BukkitRunnable timeoutTask;

    /**
     * Instantiates a new Tpa request.
     *
     * @param sender      the sender
     * @param target      the target
     * @param timeoutTask the timeout task
     */
    @Deprecated
    public TpaRequest(Player sender, Player target, BukkitRunnable timeoutTask) {
        this.sender = sender;
        this.target = target;
        this.timeoutTask = timeoutTask;
    }

    /**
     * Instantiates a new Tpa request.
     *
     * @param sender the sender
     * @param target the target
     */
    public TpaRequest(Player sender, Player target) {
        this.sender = sender;
        this.target = target;
    }

    public BukkitRunnable getTimeoutTask() {
        return timeoutTask;
    }

    public void setTimeoutTask(BukkitRunnable timeoutTask) {
        this.timeoutTask = timeoutTask;
    }

    @Override
    public boolean equals(Object obj) {
        TpaRequest that = (TpaRequest) obj;
        return sender.equals(that.sender) && target.equals(that.target);
    }
}

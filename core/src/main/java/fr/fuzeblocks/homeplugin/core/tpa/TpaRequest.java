package fr.fuzeblocks.homeplugin.core.tpa;

import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Objects;

/**
 * The type Tpa request.
 */
public class TpaRequest {
    public enum RequestType {TPA, TPAHERE}
    /**
     * The Sender.
     */
    public final Player sender;
    /**
     * The Target.
     */
    public final Player target;

    /**
     * The Type.
     */
    public final RequestType type;


    /**
     * The Timeout task.
     */
    public BukkitRunnable timeoutTask;

    /**
     * Instantiates a new Tpa request.
     *
     * @param sender the sender
     * @param target the target
     */
    public TpaRequest(Player sender, Player target) {
        this.sender = sender;
        this.target = target;
        this.type = RequestType.TPA;
    }

    public TpaRequest(Player sender, Player target, RequestType type) {
        this.sender = sender;
        this.target = target;
        this.type = type;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof TpaRequest)) {
            return false;
        }
        TpaRequest that = (TpaRequest) obj;
        if (sender == null || target == null || that.sender == null || that.target == null) {
            return false;
        }
        return sender.getUniqueId().equals(that.sender.getUniqueId())
                && target.getUniqueId().equals(that.target.getUniqueId()) && type == that.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                sender != null ? sender.getUniqueId() : null,
                target != null ? target.getUniqueId() : null,
                type
        );
    }
}
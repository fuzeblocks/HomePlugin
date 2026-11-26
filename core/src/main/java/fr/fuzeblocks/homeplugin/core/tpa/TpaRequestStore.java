package fr.fuzeblocks.homeplugin.core.tpa;

import org.bukkit.entity.Player;

import java.util.Set;

/**
 * The interface Tpa request store.
 */
public interface TpaRequestStore {
    /**
     * Add tpa request.
     *
     * @param sender the sender
     * @param target the target
     */
    void addTpaRequest(Player sender, Player target);


    /**
     * Has tpa request boolean.
     *
     * @param sender the sender
     * @param target the target
     * @return the boolean
     */
    boolean hasTpaRequest(Player sender, Player target);

    /**
     * Remove tpa request.
     *
     * @param sender the sender
     * @param target the target
     */
    void removeTpaRequest(Player sender, Player target);

    /**
     * Gets target with sender.
     *
     * @param sender the sender
     * @return list of targets associated with the sender
     */
    Set<Player> getTargetsWithSender(Player sender);
    
    /**
     * Gets senders with target.
     *
     * @param target the target
     * @return list of senders associated with the target
     */
    Set<Player> getSendersWithTarget(Player target);

    /**
     * Gets all tpa senders.
     *
     * @return the all tpa senders
     */
    Set<Player> getAllTpaSenders();
}

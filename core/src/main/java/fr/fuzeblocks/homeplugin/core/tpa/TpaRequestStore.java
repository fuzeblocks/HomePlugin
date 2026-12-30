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
    TpaRequest addTpaRequest(Player sender, Player target);

    /**
     * Add tpa request.
     *
     * @param request the request
     */
    boolean addTpaRequest(TpaRequest request);


    /**
     * Has tpa request boolean.
     *
     * @param sender the sender
     * @param target the target
     * @return the boolean
     */
    boolean hasTpaRequest(Player sender, Player target);

    /**
     * Has tpa request boolean.
     *
     * @param request the request
     * @return the boolean
     */
    boolean hasTpaRequest(TpaRequest request);

    /**
     * Remove tpa request.
     *
     * @param sender the sender
     * @param target the target
     */
    void removeTpaRequest(Player sender, Player target);

    /**
     * Remove tpa request.
     *
     * @param request the request
     */
    void removeTpaRequest(TpaRequest request);


    /**
     * Gets tpa request.
     *
     * @param sender the sender
     * @param target the target
     * @return the tpa request
     */
    TpaRequest getTpaRequest(Player sender, Player target);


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

}

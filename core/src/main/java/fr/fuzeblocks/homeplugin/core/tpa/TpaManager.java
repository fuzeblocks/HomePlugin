package fr.fuzeblocks.homeplugin.core.tpa;

import fr.fuzeblocks.homeplugin.HomePlugin;
import fr.fuzeblocks.homeplugin.core.cache.CacheManager;
import fr.fuzeblocks.homeplugin.core.language.LanguageManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manager for handling TPA (teleport request) system.
 */
public class TpaManager {


    private static final int TIMEOUT_SECONDS = HomePlugin.getConfigurationSection()
            .getInt("Config.Tpa.Tpa-duration", 30);
    private static final String TPA = "TpaCommand.";
    private static final Map<UUID, BukkitRunnable> timeoutTasks = new ConcurrentHashMap<>();

    /**
     * Sends a TPA request from sender to target.
     *
     * @param sender The player sending the request
     * @param target The player receiving the request
     * @return true if request was sent successfully, false otherwise
     */
    public static boolean sendTpaRequest(Player sender, Player target) {
        if (sender == null || target == null || !sender.isOnline() || !target.isOnline()) {
            return false;
        }

        CacheManager cacheManager = CacheManager.getInstance();
        if (cacheManager == null) {
            return false;
        }

        UUID senderId = sender.getUniqueId();
        LanguageManager languageManager = HomePlugin.getLanguageManager();

        if (!cacheManager.getTargetsWithSender(sender).isEmpty()) {
            sender.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-request-exists"));
            return false;
        }

        sender.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-request-sent")
                .replace("%player%", target.getName()));

        sendRequestNotification(sender, target, languageManager);

        cacheManager.addTpaRequest(sender, target);

        startTimeoutTask(sender, target, senderId, cacheManager, languageManager);

        return true;
    }

    /**
     * Sends the interactive request notification to the target player.
     *
     * @param sender          The sender of the request
     * @param target          The receiver of the request
     * @param languageManager The language manager instance
     */
    private static void sendRequestNotification(Player sender, Player target, LanguageManager languageManager) {
        String receivedBase = languageManager.getStringWithColor(TPA + "Tpa-request-received")
                .replace("%player%", sender.getName());
        target.sendMessage(receivedBase);

        Component prompt = Component.text("  ", NamedTextColor.DARK_GRAY);

        Component accept = Component.text("[ᴀᴄᴄᴇᴘᴛ]", NamedTextColor.GREEN, TextDecoration.BOLD)
                .clickEvent(ClickEvent.runCommand("/tpaccept " + sender.getName()))
                .hoverEvent(HoverEvent.showText(Component.text("Click to accept teleport request", NamedTextColor.GRAY)));

        Component separator = Component.text("  ", NamedTextColor.DARK_GRAY);

        Component deny = Component.text("[ᴅᴇɴʏ]", NamedTextColor.RED, TextDecoration.BOLD)
                .clickEvent(ClickEvent.runCommand("/tpdeny " + sender.getName()))
                .hoverEvent(HoverEvent.showText(Component.text("Click to deny teleport request", NamedTextColor.GRAY)));

        HomePlugin.getAdventure().player(target).sendMessage(
                prompt.append(accept).append(separator).append(deny)
        );
    }

    /**
     * Starts the timeout task for a TPA request.
     *
     * @param sender          The sender of the request
     * @param target          The receiver of the request
     * @param senderId        The sender's UUID
     * @param cacheManager    The cache manager instance
     * @param languageManager The language manager instance
     */
    private static void startTimeoutTask(Player sender, Player target, UUID senderId,
                                         CacheManager cacheManager, LanguageManager languageManager) {
        BukkitRunnable existingTask = timeoutTasks.get(senderId);
        if (existingTask != null) {
            existingTask.cancel();
        }

        BukkitRunnable timeoutTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (cacheManager.hasTpaRequest(sender, target)) {
                    cacheManager.removeTpaRequest(sender, target);

                    if (sender.isOnline()) {
                        sender.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-request-expired"));
                    }

                    if (target.isOnline()) {
                        target.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-request-expired-target")
                                .replace("%player%", sender.getName()));
                    }

                    timeoutTasks.remove(senderId);
                }
            }
        };

        timeoutTask.runTaskLater(
                HomePlugin.getPlugin(HomePlugin.class),
                20L * TIMEOUT_SECONDS
        );
        timeoutTasks.put(senderId, timeoutTask);
    }

    /**
     * Cancels an active TPA request.
     *
     * @param sender The sender of the request
     * @param target The target of the request
     */
    public static void cancelRequest(Player sender, Player target) {
        if (sender == null) {
            return;
        }

        CacheManager cacheManager = CacheManager.getInstance();
        if (cacheManager != null) {
            if (cacheManager.hasTpaRequest(sender, target)) {
                cacheManager.removeTpaRequest(sender, target);
            }
        }

        BukkitRunnable task = timeoutTasks.remove(sender.getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }


    /**
     * Cancels an active TPA request using only the sender UUID.
     * <p>
     * This method is primarily used by command flows that only keep UUIDs.
     * If the sender is currently online, related cached request entries are removed.
     * The timeout task is always cancelled when present.
     *
     * @param senderId sender UUID that owns the request
     */
    public static void cancelRequest(UUID senderId) {
        if (senderId == null) {
            return;
        }

        Player sender = Bukkit.getPlayer(senderId);
        CacheManager cacheManager = CacheManager.getInstance();

        if (sender != null && cacheManager != null) {
            Set<Player> targets = cacheManager.getTargetsWithSender(sender);
            for (Player target : targets) {
                cacheManager.removeTpaRequest(sender, target);
            }
        }

        BukkitRunnable task = timeoutTasks.remove(senderId);
        if (task != null) {
            task.cancel();
        }
    }


    /**
     * Checks if a player has an active request.
     *
     * @param player The sender player
     * @param target The target player
     * @return true if there's an active request, false otherwise
     */
    public static boolean hasRequest(Player player, Player target) {
        if (player == null || target == null) {
            return false;
        }

        CacheManager cacheManager = CacheManager.getInstance();
        if (cacheManager == null) {
            return false;
        }

        return cacheManager.hasTpaRequest(player, target);
    }

    /**
     * Checks if a target UUID currently has at least one pending TPA request.
     * <p>
     * Returns {@code false} when the target is unknown, offline, or when the cache
     * manager is unavailable.
     *
     * @param targetId target UUID to inspect
     * @return {@code true} when at least one sender is waiting for this target
     */
    public static boolean hasRequest(UUID targetId) {
        if (targetId == null) {
            return false;
        }

        Player target = Bukkit.getPlayer(targetId);
        if (target == null) {
            return false;
        }

        CacheManager cacheManager = CacheManager.getInstance();
        if (cacheManager == null) {
            return false;
        }

        return !cacheManager.getSendersWithTarget(target).isEmpty();
    }

    /**
     * Retrieves one pending TPA request for a target UUID.
     * <p>
     * The current store exposes senders as a set; when multiple senders exist,
     * this method returns the first available sender from that set.
     *
     * @param targetId target UUID linked to pending requests
     * @return a {@link TpaRequest}, or {@code null} if nothing is pending
     */
    public static TpaRequest getRequest(UUID targetId) {
        if (targetId == null) {
            return null;
        }

        Player target = Bukkit.getPlayer(targetId);
        if (target == null) {
            return null;
        }

        CacheManager cacheManager = CacheManager.getInstance();
        if (cacheManager == null) {
            return null;
        }

        Set<Player> senders = cacheManager.getSendersWithTarget(target);
        if (senders.isEmpty()) {
            return null;
        }

        // A target should normally have one active sender at a time; take the first entry.
        Player sender = senders.iterator().next();
        return new TpaRequest(sender, target);
    }
}
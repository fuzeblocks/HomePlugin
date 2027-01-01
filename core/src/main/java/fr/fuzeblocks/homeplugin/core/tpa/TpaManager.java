package fr.fuzeblocks.homeplugin.core.tpa;

import fr.fuzeblocks.homeplugin.HomePlugin;
import fr.fuzeblocks.homeplugin.core.cache.CacheManager;
import fr.fuzeblocks.homeplugin.core.language.LanguageManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manager for handling TPA (teleport request) system.
 */
public class TpaManager {

    private static final int TIMEOUT_SECONDS = HomePlugin.getConfigurationSection()
            .getInt("Config.Tpa.Tpa-duration", 30);
    private static final String TPA = "TpaCommand.";
    private static final Map<String, BukkitRunnable> TIMEOUT_TASKS = new ConcurrentHashMap<>();

    public static int getTimeoutSeconds() {
        return TIMEOUT_SECONDS;
    }

    /**
     * Sends a TPA request from sender to target.
     *
     * @param sender The player sending the request
     * @param target The player receiving the request
     * @param type   The type of the TPA request
     * @return true if request was sent successfully, false otherwise
     */
    public static boolean sendTpaRequest(Player sender, Player target, TpaRequest.RequestType type) {
        if (sender == null || target == null || !sender.isOnline() || !target.isOnline()) {
            return false;
        }

        CacheManager cacheManager = CacheManager.getInstance();
        if (cacheManager == null) {
            return false;
        }

        LanguageManager languageManager = HomePlugin.getLanguageManager();

        if (type == null) {
            return false;
        }

        TpaRequest tpaRequest = new TpaRequest(sender, target, type);

        if (cacheManager.hasTpaRequest(sender, target)) {
            sender.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-already-sent")
                    .replace("%player%", target.getName()));
            return false;
        }
        if (!cacheManager.addTpaRequest(tpaRequest)) {
            return false;
        }

        if (type == TpaRequest.RequestType.TPAHERE) {

            sender.sendMessage(languageManager.getStringWithColor(TPA + "Tpahere-request-sent")
                    .replace("%player%", target.getName()));

        } else if (type == TpaRequest.RequestType.TPA) {

            sender.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-request-sent")
                    .replace("%player%", target.getName()));
        }
        sendRequestNotification(sender, target, type ,languageManager);
        startTimeoutTask(tpaRequest, cacheManager, languageManager);

        if (TpaAutoManager.shouldAutoAccept(target, type)) {
            handleAutoAccept(sender, target, tpaRequest, languageManager);
        }

        return true;
    }

    /**
     * Handles automatic acceptance of a TPA request.
     *
     * @param sender          The sender of the request
     * @param target          The receiver of the request
     * @param tpaRequest      The TPA request
     * @param languageManager The language manager instance
     */
    private static void handleAutoAccept(Player sender, Player target, TpaRequest tpaRequest, LanguageManager languageManager) {
        TpaManager.cancelRequest(tpaRequest);

        Location targetLocation = target.getLocation();
        if (targetLocation.getWorld() == null) {
            target.sendMessage(languageManager.getStringWithColor("Language.Invalid-world"));
            return;
        }

        if (!sender.isOnline()) {
            target.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-player-offline")
                    .replace("%player%", sender.getName()));
            return;
        }

        fr.fuzeblocks.homeplugin.core.task.TeleportationManager.teleportPlayerToTpa(tpaRequest);

        sender.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-accepted-by-target")
                .replace("%player%", target.getName()));

        target.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-accepted")
                .replace("%player%", sender.getName()));
    }

    /**
     * Sends the interactive request notification to the target player.
     *
     * @param sender          The sender of the request
     * @param target          The receiver of the request
     * @param type            The type of the TPA request
     * @param languageManager The language manager instance
     */
    private static void sendRequestNotification(Player sender, Player target, TpaRequest.RequestType type, LanguageManager languageManager) {

        if (type == TpaRequest.RequestType.TPA) {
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
        } else if (type == TpaRequest.RequestType.TPAHERE) {
            String receivedBase = languageManager.getStringWithColor(TPA + "Tpahere-request-received")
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
    }


    /**
     * Starts the timeout task for a TPA request.
     *
     * @param tpaRequest      The TPA request
     * @param cacheManager    The cache manager instance
     * @param languageManager The language manager instance
     */
    private static void startTimeoutTask(TpaRequest tpaRequest, CacheManager cacheManager, LanguageManager languageManager) {
        String key = getTaskKey(tpaRequest.sender, tpaRequest.target);
        BukkitRunnable existingTask = TIMEOUT_TASKS.remove(key);
        if (existingTask != null) {
            existingTask.cancel();
        }

        BukkitRunnable timeoutTask = new BukkitRunnable() {
            @Override
            public void run() {
                TIMEOUT_TASKS.remove(key);
                if (cacheManager.hasTpaRequest(tpaRequest.sender, tpaRequest.target)) {
                    cacheManager.removeTpaRequest(tpaRequest);

                    if (tpaRequest.sender.isOnline()) {
                        tpaRequest.sender.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-request-expired"));
                    }

                    if (tpaRequest.target.isOnline()) {
                        tpaRequest.target.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-request-expired-target")
                                .replace("%player%", tpaRequest.sender.getName()));
                    }
                }
                tpaRequest.timeoutTask = null;
            }
        };

        timeoutTask.runTaskLater(
                HomePlugin.getPlugin(HomePlugin.class),
                20L * TIMEOUT_SECONDS
        );
        tpaRequest.timeoutTask = timeoutTask;
        TIMEOUT_TASKS.put(key, timeoutTask);
    }

    /**
     * Cancels an active TPA request.
     *
     * @param tpaRequest The TPA request to cancel
     */
    public static void cancelRequest(TpaRequest tpaRequest) {
        if (tpaRequest == null || tpaRequest.sender == null || tpaRequest.target == null) {
            return;
        }
        cancelRequest(tpaRequest.sender, tpaRequest.target);
        if (tpaRequest.timeoutTask != null) {
            tpaRequest.timeoutTask.cancel();
            tpaRequest.timeoutTask = null;
        }
    }

    /**
     * Cancels an active TPA request between a sender and a target.
     *
     * @param sender The sender player
     * @param target The target player
     */
    public static void cancelRequest(Player sender, Player target) {
        if (sender == null || target == null) {
            return;
        }

        CacheManager cacheManager = CacheManager.getInstance();
        if (cacheManager != null && cacheManager.hasTpaRequest(sender, target)) {
            cacheManager.removeTpaRequest(new TpaRequest(sender, target));
        }

        String key = getTaskKey(sender, target);
        BukkitRunnable task = TIMEOUT_TASKS.remove(key);
        if (task != null) {
            task.cancel();
        }
    }

    /**
     * Retrieves the TPA request between a sender and a target.
     *
     * @param sender
     * @param target
     * @return
     */
    public static TpaRequest getRequest(Player sender, Player target) {
        if (sender == null || target == null) {
            return null;
        }

        CacheManager cacheManager = CacheManager.getInstance();
        if (cacheManager == null) {
            return null;
        }

        return cacheManager.getTpaRequest(sender, target);
    }

    /**
     * Retrieves a list of player names to whom the sender has sent TPA requests.
     *
     * @param sender The player who sent the requests
     * @return A list of player names who have received TPA requests from the sender
     */
    public static List<String> getSentTpaRequests(Player sender) {
        if (sender == null) {
            return List.of();
        }

        CacheManager cacheManager = CacheManager.getInstance();
        if (cacheManager == null) {
            return List.of();
        }

        List<String> sentRequests = new ArrayList<>();

        for (Player target : cacheManager.getTargetsWithSender(sender)) {
            if (target != null && target.isOnline()) {
                TpaRequest request = cacheManager.getTpaRequest(sender, target);
                if (request != null) {
                    sentRequests.add(target.getName());
                }
            }
        }
        return sentRequests;
    }

    /**
     * Checks if a player has an active request to a specific target.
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

    private static String getTaskKey(Player sender, Player target) {
        return sender.getUniqueId() + ":" + target.getUniqueId();
    }
}
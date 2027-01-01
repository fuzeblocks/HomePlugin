package fr.fuzeblocks.homeplugin.core.task;

import fr.fuzeblocks.homeplugin.HomePlugin;
import fr.fuzeblocks.homeplugin.core.language.LanguageManager;
import fr.fuzeblocks.homeplugin.core.status.StatusManager;
import fr.fuzeblocks.homeplugin.core.tpa.TpaRequest;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * The type Teleportation manager.
 */
public class TeleportationManager {

    private static final String HOME_PREFIX = "Home.";
    private static final String WARP_PREFIX = "Warp.";
    private static final String LANGUAGE_PREFIX = "Language.";
    private static final LanguageManager languageManager = HomePlugin.getLanguageManager();

    /**
     * Teleport player to home.
     *
     * @param player   the player
     * @param homeName the home name
     */
    public static void teleportPlayerToHome(Player player, String homeName) {
        sendHomeTeleportMessage(player, homeName);

        Location location = HomePlugin.getHomeManager().getHomeLocation(player, homeName);

        // Early return if world is not loaded
        if (location == null || location.getWorld() == null) {
            player.sendMessage(languageManager.getStringWithColor(HOME_PREFIX + "Home-world-not-loaded"));
            return;
        }

        startHomeTeleportTask(player, homeName, location);
    }

    /**
     * Teleport player to spawn.
     *
     * @param player the player
     */
    public static void teleportPlayerToSpawn(Player player) {
        sendSpawnTeleportMessage(player);
        startSpawnTeleportTask(player);
    }

    /**
     * Teleport player to warp.
     *
     * @param player   the player
     * @param warpName the warp name
     */
    public static void teleportPlayerToWarp(Player player, String warpName) {
        sendWarpTeleportMessage(player, warpName);

        Location location = HomePlugin.getWarpManager().getWarp(warpName).getLocation();

        if (location == null || location.getWorld() == null) {
            player.sendMessage(languageManager.getStringWithColor(WARP_PREFIX + "Warp-world-not-loaded"));
            return;
        }

        startWarpTeleportTask(player, warpName, location);
    }

    /**
     * Teleport player to TPA.
     *
     * @param request the TPA request
     */
    public static void teleportPlayerToTpa(TpaRequest request) {
        if (request.type == TpaRequest.RequestType.TPAHERE) {
            sendTpaTeleportMessage(request.target, request.sender.getName());
            startTpaTeleportTask(request.target, request.sender.getLocation());
        } else {
            sendTpaTeleportMessage(request.sender, request.target.getName());
            startTpaTeleportTask(request.sender, request.target.getLocation());
        }
    }


    /**
     * Starts a home teleport task for the player.
     *
     * @param player   the player
     * @param homeName the home name
     * @param location the target location
     */
    private static void startHomeTeleportTask(Player player, String homeName, Location location) {
        TaskManager taskManager = new TaskManager();
        taskManager.homeTask(homeName, player, location);
        taskManager.startTeleportTask();

        StatusManager.setPlayerStatus(player, true);
        TaskSaveUtils.setTaskManagerInstance(player, taskManager);
    }

    /**
     * Starts a spawn teleport task for the player.
     *
     * @param player the player
     */
    private static void startSpawnTeleportTask(Player player) {
        TaskManager taskManager = new TaskManager();
        taskManager.spawnTask(player);
        taskManager.startTeleportTask();

        StatusManager.setPlayerStatus(player, true);
        TaskSaveUtils.setTaskManagerInstance(player, taskManager);
    }

    private static void startWarpTeleportTask(Player player, String warpName, Location location) {
        TaskManager taskManager = new TaskManager();
        taskManager.warpTask(warpName, player, location);
        taskManager.startTeleportTask();

        StatusManager.setPlayerStatus(player, true);
        TaskSaveUtils.setTaskManagerInstance(player, taskManager);
    }

    /**
     * Starts a TPA teleport task for the player.
     *
     * @param sender         the sender
     * @param targetLocation the target location
     */
    private static void startTpaTeleportTask(Player sender, Location targetLocation) {
        TaskManager taskManager = new TaskManager();
        taskManager.tpaTask(sender, targetLocation);
        taskManager.startTeleportTask();

        StatusManager.setPlayerStatus(sender, true);
        TaskSaveUtils.setTaskManagerInstance(sender, taskManager);
    }

    /**
     * Sends spawn teleport start message to player.
     *
     * @param player the player
     */
    private static void sendSpawnTeleportMessage(Player player) {
        String message = languageManager.getStringWithColor(LANGUAGE_PREFIX + "Start-of-teleportation-for-spawn");
        player.sendMessage(message);
    }

    /**
     * Sends home teleport start message to player.
     *
     * @param player   the player
     * @param homeName the home name
     */
    private static void sendHomeTeleportMessage(Player player, String homeName) {
        String message = languageManager.getStringWithColor(LANGUAGE_PREFIX + "Start-of-teleportation") + " " + homeName;
        player.sendMessage(message);
    }

    private static void sendWarpTeleportMessage(Player player, String warpName) {
        String message = languageManager.getStringWithColor(LANGUAGE_PREFIX + "Start-of-teleportation-for-warp") + " " + warpName;
        player.sendMessage(message);
    }

    private static void sendTpaTeleportMessage(Player sender, String targetName) {
        String message = languageManager.getStringWithColor(LANGUAGE_PREFIX + "Start-of-teleportation-for-tpa").replace("%player%", targetName);
        sender.sendMessage(message);
    }
}
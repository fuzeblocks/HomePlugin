package fr.fuzeblocks.homeplugin.core.tpa;

import fr.fuzeblocks.homeplugin.HomePlugin;
import fr.fuzeblocks.homeplugin.core.language.LanguageManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manager for handling auto-teleport requests.
 */
public class TpaAutoManager {

    private static final Map<UUID, Boolean> autoAccepts = new ConcurrentHashMap<>();

    /**
     * Gets auto-accept status for a player.
     *
     * @param uuid the player uuid
     * @return true if auto-accept is enabled, false otherwise
     */
    public static boolean isAutoAcceptEnabled(UUID uuid) {
        return autoAccepts.getOrDefault(uuid, false);
    }

    /**
     * Toggles auto-accept status for a player.
     *
     * @param player the player
     * @return true if auto-accept is now enabled, false otherwise
     */
    public static boolean toggleAutoAccept(Player player) {
        boolean current = isAutoAcceptEnabled(player.getUniqueId());
        boolean next = !current;
        autoAccepts.put(player.getUniqueId(), next);
        return next;
    }

    /**
     * Checks if a player should auto-accept a request.
     *
     * @param player the player receiving the request
     * @param type   the type of the request
     * @return true if the request should be auto-accepted, false otherwise
     */
    public static boolean shouldAutoAccept(Player player, TpaRequest.RequestType type) {
        if (!isAutoAcceptEnabled(player.getUniqueId())) {
            return false;
        }
        // Default: only accept TPA, not TPAHERE.
        // This can be checked against config if needed.
        return type == TpaRequest.RequestType.TPA;
    }
}

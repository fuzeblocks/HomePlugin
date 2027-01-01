package fr.fuzeblocks.homeplugin.other.commands.tpa;

import fr.fuzeblocks.homeplugin.HomePlugin;
import fr.fuzeblocks.homeplugin.core.language.LanguageManager;
import fr.fuzeblocks.homeplugin.core.tpa.TpaAutoManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

/**
 * Command to toggle auto-accept for teleport requests.
 */
public class TpAutoCommand implements CommandExecutor {

    private static final String LANG = "Language.";

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String[] args) {
        final LanguageManager languageManager = HomePlugin.getLanguageManager();

        if (!(sender instanceof Player)) {
            sender.sendMessage(languageManager.getStringWithColor(LANG + "Only-a-player-can-execute"));
            return false;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("homeplugin.command.tpauto.use")) {
            player.sendMessage(languageManager.getStringWithColor(LANG + "No-permission"));
            return false;
        }

        boolean newState = TpaAutoManager.toggleAutoAccept(player);
        
        if (newState) {
            player.sendMessage(languageManager.getStringWithColor("Auto-accept enabled for teleport requests."));
        } else {
            player.sendMessage(languageManager.getStringWithColor("Auto-accept disabled for teleport requests."));
        }

        return true;
    }
}
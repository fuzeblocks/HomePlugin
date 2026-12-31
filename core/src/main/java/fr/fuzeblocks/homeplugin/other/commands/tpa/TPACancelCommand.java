package fr.fuzeblocks.homeplugin.other.commands.tpa;

import fr.fuzeblocks.homeplugin.HomePlugin;
import fr.fuzeblocks.homeplugin.core.language.LanguageManager;
import fr.fuzeblocks.homeplugin.core.tpa.TpaManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

public class TPACancelCommand implements CommandExecutor {
    private static final String TPA = "TpaCommand.";
    private static final String LANG = "Language.";


    // /tpacancel <player>
    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String[] args) {
        final LanguageManager languageManager = HomePlugin.getLanguageManager();

        if (!(sender instanceof Player)) {
            sender.sendMessage(languageManager.getStringWithColor(LANG + "Only-a-player-can-execute"));
            return false;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("homeplugin.command.tpa.use")) {
            player.sendMessage(languageManager.getStringWithColor(LANG + "No-permission"));
            return false;
        }

        if (args.length != 1) {
            player.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-cancel-usage"));
            return false;
        }

        return cancelTpaRequest(player, args[0], languageManager);
    }

    private boolean cancelTpaRequest(Player player, @NonNull String targetName, LanguageManager languageManager) {
        Player targetPlayer = Bukkit.getPlayer(targetName);

        if (targetPlayer == null || !targetPlayer.isOnline()) {
            player.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-player-not-found")
                    .replace("%player%", targetName));
            return false;
        }

        if (!TpaManager.hasRequest(player, targetPlayer)) {
            player.sendMessage(languageManager.getStringWithColor(TPA + "Tpa-request-not-found")
                    .replace("%player%", targetName));
            return false;
        }

        TpaManager.cancelRequest(player, targetPlayer);
        return true;
    }
}
package fr.fuzeblocks.homeplugin.other.commands.tpa;

import fr.fuzeblocks.homeplugin.HomePlugin;
import fr.fuzeblocks.homeplugin.core.cache.CacheManager;
import fr.fuzeblocks.homeplugin.core.economy.EconomyManager;
import fr.fuzeblocks.homeplugin.core.event.OnTpaCreatedEvent;
import fr.fuzeblocks.homeplugin.core.language.LanguageManager;
import fr.fuzeblocks.homeplugin.core.tpa.TpaManager;
import fr.fuzeblocks.homeplugin.core.tpa.TpaRequest;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

public class TPAHereCommand implements CommandExecutor {
    private static final String TPA = "TpaCommand.";
    private static final String LANG = "Language.";


    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String[] args) {
        final LanguageManager languageManager = HomePlugin.getLanguageManager();

        if (!(sender instanceof Player)) {
            sender.sendMessage(languageManager.getStringWithColor(LANG + "Only-a-player-can-execute"));
            return false;
        }
        Player player = (Player) sender;

        if (!player.hasPermission("homeplugin.command.tpahere.use")) { //TODO: Add permission node to config.yml
            player.sendMessage(languageManager.getStringWithColor(LANG + "No-permission"));
            return false;
        }
        if (args.length != 1) {
            player.sendMessage(languageManager.getStringWithColor(TPA + "Tpahere-usage-message")); //TODO: Add usage message to config.yml
            return false;
        }

        return sendTpahereRequest(player, args[0], languageManager);
    }
    private boolean sendTpahereRequest(Player sender, String targetName, LanguageManager languageManager) {
        Player target = sender.getServer().getPlayer(targetName);

        if (target == null || !target.isOnline()) {
            sender.sendMessage(languageManager.getStringWithColor(TPA + "Target-player-not-found"));
            return false;
        }

        TpaRequest tpaRequest = new TpaRequest(sender, target, TpaRequest.RequestType.TPAHERE);
        OnTpaCreatedEvent event = new OnTpaCreatedEvent(tpaRequest);
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled()) {
            return false;
        }

        double price = EconomyManager.getTpaRequestPrice();
        if (price > 0 && !EconomyManager.pay(sender, price)) {
            sender.sendMessage(languageManager.getStringWithColor(LANG + "Not-Enough-Money"));
            return false;
        }

        boolean success = TpaManager.sendTpaRequest(sender, target, TpaRequest.RequestType.TPAHERE);

        if (!success) {
            sender.sendMessage(languageManager.getStringWithColor(TPA + "Tpahere-send-failed"));
            return false;
        }

        return true;
    }
}

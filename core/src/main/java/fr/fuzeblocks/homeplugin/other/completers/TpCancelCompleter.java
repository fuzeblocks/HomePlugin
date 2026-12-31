package fr.fuzeblocks.homeplugin.other.completers;

import fr.fuzeblocks.homeplugin.core.tpa.TpaManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class TpCancelCompleter implements TabCompleter {
    @Override
    public @Nullable List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, @NonNull String[] args) {
        //Return a list of every sent TPA requests for the player executing the command
        return (TpaManager.getSentTpaRequests((Player) sender));
    }
}

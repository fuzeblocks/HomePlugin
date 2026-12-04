package fr.fuzeblocks.homeplugin.core.tpa;

import org.bukkit.entity.Player;

import java.util.Set;

/**
 * The type Local tpa request store.
 */
public class LocalTpaRequestStore implements TpaRequestStore {
    private final Set<TpaRequest> tpaRequests = new java.util.HashSet<>();

    @Override
    public TpaRequest addTpaRequest(Player sender, Player target) {
        if (sender == null || target == null || !sender.isOnline() || !target.isOnline()) {
            return null;
        }
        TpaRequest request = new TpaRequest(sender, target);
        tpaRequests.add(request);

        return request;
    }

    @Override
    public boolean addTpaRequest(TpaRequest request) {
        if (request == null) {
            return false;
        }
        tpaRequests.add(request);
        return true;
    }

    @Override
    public boolean hasTpaRequest(Player sender, Player target) {
        return tpaRequests.contains(new TpaRequest(sender, target));
    }

    @Override
    public void removeTpaRequest(Player sender, Player target) {
        tpaRequests.remove(new TpaRequest(sender, target));
    }

    @Override
    public void removeTpaRequest(TpaRequest request) {
        tpaRequests.remove(request);
    }

    @Override
    public TpaRequest getTpaRequest(Player sender, Player target) {
        for (TpaRequest request : tpaRequests) {
            if (request.sender.equals(sender) && request.target.equals(target)) {
                return request;
            }
        }
        return null;
    }

    @Override
    public Set<Player> getTargetsWithSender(Player sender) {
        return tpaRequests.stream()
                .filter(request -> request.sender.equals(sender))
                .map(request -> request.target)
                .collect(java.util.stream.Collectors.toSet());
    }

    @Override
    public Set<Player> getSendersWithTarget(Player target) {
        return tpaRequests.stream()
                .filter(request -> request.target.equals(target))
                .map(request -> request.sender)
                .collect(java.util.stream.Collectors.toSet());
    }
}
package fr.fuzeblocks.homeplugin.core.tpa;

import org.bukkit.entity.Player;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * The type Local tpa request store.
 */
public class LocalTpaRequestStore implements TpaRequestStore {
    private final Set<TpaRequest> tpaRequests = ConcurrentHashMap.newKeySet();

    @Override
    public TpaRequest addTpaRequest(Player sender, Player target) {
        if (sender == null || target == null || !sender.isOnline() || !target.isOnline()) {
            return null;
        }
        TpaRequest request = new TpaRequest(sender, target);
        return addTpaRequest(request) ? request : null;
    }

    @Override
    public boolean addTpaRequest(TpaRequest request) {
        if (request == null || request.sender == null || request.target == null) {
            return false;
        }
        return tpaRequests.add(request);
    }

    @Override
    public boolean hasTpaRequest(Player sender, Player target) {
        if (sender == null || target == null) {
            return false;
        }
        return tpaRequests.contains(new TpaRequest(sender, target));
    }

    @Override
    public boolean hasTpaRequest(TpaRequest request) {
        if (request == null) {
            return false;
        }
        return tpaRequests.contains(request);
    }

    @Override
    public void removeTpaRequest(Player sender, Player target) {
        if (sender == null || target == null) {
            return;
        }
        tpaRequests.remove(new TpaRequest(sender, target));
    }

    @Override
    public void removeTpaRequest(TpaRequest request) {
        if (request == null) {
            return;
        }
        tpaRequests.remove(request);
    }

    @Override
    public TpaRequest getTpaRequest(Player sender, Player target) {
        if (sender == null || target == null) {
            return null;
        }
        for (TpaRequest request : tpaRequests) {
            if (request.sender.getUniqueId().equals(sender.getUniqueId())
                    && request.target.getUniqueId().equals(target.getUniqueId())) {
                return request;
            }
        }
        return null;
    }

    @Override
    public Set<Player> getTargetsWithSender(Player sender) {
        if (sender == null) {
            return Set.of();
        }
        return tpaRequests.stream()
                .filter(request -> request.sender.getUniqueId().equals(sender.getUniqueId()))
                .map(request -> request.target)
                .filter(Player::isOnline)
                .collect(Collectors.toSet());
    }

    @Override
    public Set<Player> getSendersWithTarget(Player target) {
        if (target == null) {
            return Set.of();
        }
        return tpaRequests.stream()
                .filter(request -> request.target.getUniqueId().equals(target.getUniqueId()))
                .map(request -> request.sender)
                .filter(Player::isOnline)
                .collect(Collectors.toSet());
    }
}
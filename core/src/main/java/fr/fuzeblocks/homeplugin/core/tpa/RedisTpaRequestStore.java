package fr.fuzeblocks.homeplugin.core.tpa;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import redis.clients.jedis.JedisPooled;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * The type Redis tpa request store.
 */
public class RedisTpaRequestStore implements TpaRequestStore {

    private static final String KEY_PREFIX = "tpa_request:";
    private static final String FIELD_TPA_TARGET = "tpa_target";
    private final JedisPooled jedis;

    /**
     * Instantiates a new Redis tpa request store.
     *
     * @param jedis the jedis
     */
    public RedisTpaRequestStore(JedisPooled jedis) {
        this.jedis = jedis;
    }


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

        jedis.hset(getSenderKey(request.sender), FIELD_TPA_TARGET, request.target.getUniqueId().toString());
        return true;
    }

    @Override
    public boolean hasTpaRequest(Player sender, Player target) {
        if (sender == null || target == null) {
            return false;
        }

        String stored = jedis.hget(getSenderKey(sender), FIELD_TPA_TARGET);
        return target.getUniqueId().toString().equals(stored);
    }

    @Override
    public void removeTpaRequest(Player sender, Player target) {
        if (sender == null || target == null) {
            return;
        }

        if (hasTpaRequest(sender, target)) {
            jedis.hdel(getSenderKey(sender), FIELD_TPA_TARGET);
        }
    }

    @Override
    public void removeTpaRequest(TpaRequest request) {
        if (request == null) {
            return;
        }

        removeTpaRequest(request.sender, request.target);
    }

    @Override
    public TpaRequest getTpaRequest(Player sender, Player target) {
        if (!hasTpaRequest(sender, target)) {
            return null;
        }

        return new TpaRequest(sender, target);
    }

    @Override
    public Set<Player> getTargetsWithSender(Player sender) {
        if (sender == null) {
            return Set.of();
        }

        String storedTarget = jedis.hget(getSenderKey(sender), FIELD_TPA_TARGET);
        UUID targetUuid = parseUuid(storedTarget);
        if (targetUuid == null) {
            return Set.of();
        }

        Player targetPlayer = Bukkit.getPlayer(targetUuid);
        return targetPlayer == null ? Set.of() : Set.of(targetPlayer);
    }

    @Override
    public Set<Player> getSendersWithTarget(Player target) {
        if (target == null) {
            return Set.of();
        }

        Set<String> keys = jedis.keys(KEY_PREFIX + "*");
        if (keys == null || keys.isEmpty()) {
            return Set.of();
        }

        String targetUuid = target.getUniqueId().toString();
        Set<Player> senders = new HashSet<>();

        for (String key : keys) {
            String storedTarget = jedis.hget(key, FIELD_TPA_TARGET);
            if (!targetUuid.equals(storedTarget)) {
                continue;
            }

            String senderUuidRaw = key.substring(KEY_PREFIX.length());
            UUID senderUuid = parseUuid(senderUuidRaw);
            if (senderUuid == null) {
                continue;
            }

            Player sender = Bukkit.getPlayer(senderUuid);
            if (sender != null) {
                senders.add(sender);
            }
        }

        return senders;
    }

    private String getSenderKey(Player sender) {
        return KEY_PREFIX + sender.getUniqueId();
    }

    private UUID parseUuid(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}

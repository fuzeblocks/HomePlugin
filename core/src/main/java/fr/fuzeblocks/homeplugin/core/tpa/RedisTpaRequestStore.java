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

    private static final String SENDER_KEY_PREFIX = "tpa_request:sender:";
    private static final String TARGET_KEY_PREFIX = "tpa_request:target:";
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

        String senderUuid = request.sender.getUniqueId().toString();
        String targetUuid = request.target.getUniqueId().toString();

        String senderKey = getSenderKey(senderUuid);
        String targetKey = getTargetKey(targetUuid);

        long added = jedis.sadd(senderKey, targetUuid);
        jedis.sadd(targetKey, senderUuid);

        long ttlSeconds = TpaManager.getTimeoutSeconds() + 10L;
        jedis.expire(senderKey, ttlSeconds);
        jedis.expire(targetKey, ttlSeconds);

        return added > 0;
    }

    @Override
    public boolean hasTpaRequest(Player sender, Player target) {
        if (sender == null || target == null) {
            return false;
        }

        return jedis.sismember(
                getSenderKey(sender.getUniqueId().toString()),
                target.getUniqueId().toString()
        );
    }

    @Override
    public boolean hasTpaRequest(TpaRequest request) {
        if (request == null) {
            return false;
        }
        return hasTpaRequest(request.sender, request.target);
    }

    @Override
    public void removeTpaRequest(Player sender, Player target) {
        if (sender == null || target == null) {
            return;
        }

        String senderUuid = sender.getUniqueId().toString();
        String targetUuid = target.getUniqueId().toString();

        jedis.srem(getSenderKey(senderUuid), targetUuid);
        jedis.srem(getTargetKey(targetUuid), senderUuid);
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

        String senderUuid = sender.getUniqueId().toString();
        Set<String> targetUuids = jedis.smembers(getSenderKey(senderUuid));
        if (targetUuids == null || targetUuids.isEmpty()) {
            return Set.of();
        }

        Set<Player> targets = new HashSet<>();
        for (String rawUuid : targetUuids) {
            UUID targetUuid = parseUuid(rawUuid);
            if (targetUuid == null) {
                jedis.srem(getSenderKey(senderUuid), rawUuid);
                continue;
            }

            Player targetPlayer = Bukkit.getPlayer(targetUuid);
            if (targetPlayer != null && targetPlayer.isOnline()) {
                targets.add(targetPlayer);
            } else {
                jedis.srem(getSenderKey(senderUuid), rawUuid);
                jedis.srem(getTargetKey(rawUuid), senderUuid);
            }
        }

        return targets;
    }

    @Override
    public Set<Player> getSendersWithTarget(Player target) {
        if (target == null) {
            return Set.of();
        }

        String targetUuid = target.getUniqueId().toString();
        Set<String> senderUuids = jedis.smembers(getTargetKey(targetUuid));
        if (senderUuids == null || senderUuids.isEmpty()) {
            return Set.of();
        }

        Set<Player> senders = new HashSet<>();
        for (String rawUuid : senderUuids) {
            UUID senderUuid = parseUuid(rawUuid);
            if (senderUuid == null) {
                jedis.srem(getTargetKey(targetUuid), rawUuid);
                continue;
            }

            Player senderPlayer = Bukkit.getPlayer(senderUuid);
            if (senderPlayer != null && senderPlayer.isOnline()) {
                senders.add(senderPlayer);
            } else {
                jedis.srem(getTargetKey(targetUuid), rawUuid);
                jedis.srem(getSenderKey(rawUuid), targetUuid);
            }
        }

        return senders;
    }

    private String getSenderKey(String senderUuid) {
        return SENDER_KEY_PREFIX + senderUuid;
    }

    private String getTargetKey(String targetUuid) {
        return TARGET_KEY_PREFIX + targetUuid;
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
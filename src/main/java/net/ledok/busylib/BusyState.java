package net.ledok.busylib;

import net.ledok.busylib.event.BusyStateEvents;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BusyState {
    private static final ConcurrentHashMap<UUID, Set<String>> BUSY_REASONS = new ConcurrentHashMap<>();

    private BusyState() {
    }

    public static boolean isBusy(UUID playerId) {
        Set<String> reasons = BUSY_REASONS.get(playerId);
        return reasons != null && !reasons.isEmpty();
    }

    public static boolean isBusy(ServerPlayer player) {
        return player != null && isBusy(player.getUUID());
    }

    public static Set<String> getReasons(UUID playerId) {
        Set<String> reasons = BUSY_REASONS.get(playerId);
        if (reasons == null || reasons.isEmpty()) {
            return Set.of();
        }
        return Collections.unmodifiableSet(new HashSet<>(reasons));
    }

    public static void setBusy(UUID playerId, String reason) {
        Objects.requireNonNull(playerId, "playerId");
        String normalized = normalizeReason(reason);
        boolean added = BUSY_REASONS
                .computeIfAbsent(playerId, k -> ConcurrentHashMap.newKeySet())
                .add(normalized);
        if (added) {
            BusyStateEvents.CHANGED.invoker().onChanged(playerId, normalized, true);
        }
    }

    public static void setBusy(ServerPlayer player, String reason) {
        if (player != null) {
            setBusy(player.getUUID(), reason);
        }
    }

    public static void clearBusy(UUID playerId, String reason) {
        Objects.requireNonNull(playerId, "playerId");
        String normalized = normalizeReason(reason);
        Set<String> reasons = BUSY_REASONS.get(playerId);
        if (reasons == null) {
            return;
        }
        boolean removed = reasons.remove(normalized);
        if (reasons.isEmpty()) {
            BUSY_REASONS.remove(playerId, reasons);
        }
        if (removed) {
            BusyStateEvents.CHANGED.invoker().onChanged(playerId, normalized, false);
        }
    }

    public static void clearBusy(ServerPlayer player, String reason) {
        if (player != null) {
            clearBusy(player.getUUID(), reason);
        }
    }

    public static void clearAll(UUID playerId) {
        if (playerId == null) {
            return;
        }
        Set<String> removed = BUSY_REASONS.remove(playerId);
        if (removed != null && !removed.isEmpty()) {
            for (String reason : new HashSet<>(removed)) {
                BusyStateEvents.CHANGED.invoker().onChanged(playerId, reason, false);
            }
        }
    }

    public static void clearAll(ServerPlayer player) {
        if (player != null) {
            clearAll(player.getUUID());
        }
    }

    private static String normalizeReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("reason must be non-empty");
        }
        return reason.trim();
    }
}

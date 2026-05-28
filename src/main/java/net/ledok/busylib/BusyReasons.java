package net.ledok.busylib;

import java.util.Set;

public final class BusyReasons {
    private BusyReasons() {
    }

    public static final String IN_DUEL = "duels_ld:duel";
    public static final String IN_QUEUE = "duels_ld:queue";

    public static final String IN_DUNGEON = "arenas_ld:dungeon";
    public static final String IN_RAID = "arenas_ld:raid";
    public static final String IN_MOB_ARENA = "arenas_ld:mob_arena";

    public static final String IN_MENU = "ui:menu";

    private static final Set<String> COMBAT_REASONS = Set.of(
            IN_DUEL,
            IN_DUNGEON,
            IN_RAID,
            IN_MOB_ARENA
    );

    public static boolean isCombatReason(String reason) {
        return reason != null && COMBAT_REASONS.contains(reason);
    }

    public static Set<String> combatReasons() {
        return COMBAT_REASONS;
    }
}

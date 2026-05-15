package com.monkey.teleport.rod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AttackTracker {
    private static final Map<UUID, UUID> LAST_ATTACKER = new HashMap<>();

    public static void recordAttack(UUID victim, UUID attacker) {
        LAST_ATTACKER.put(victim, attacker);
    }

    public static UUID getLastAttacker(UUID victim) {
        return LAST_ATTACKER.get(victim);
    }
}
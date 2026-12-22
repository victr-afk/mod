package com.worldwarfrontline.world;

/** Strategic decision model for the two faction commanders. */
public final class CommanderAI {
    private CommanderAI() {}

    public enum Order { HOLD, DEFEND, LIMITED_PUSH, FULL_PUSH }

    public static Order chooseOrder(int supplies, int friendlyStrength, int enemyStrength) {
        if (supplies < 15 || friendlyStrength < 2) return Order.HOLD;
        if (friendlyStrength < enemyStrength) return supplies >= 45 ? Order.DEFEND : Order.HOLD;
        if (supplies < 35 || friendlyStrength < enemyStrength + 2) return Order.DEFEND;
        if (supplies < 80 || friendlyStrength < enemyStrength + 5) return Order.LIMITED_PUSH;
        return Order.FULL_PUSH;
    }

    public static int advanceCost(Order blue, Order red) {
        if (blue == Order.HOLD || red == Order.HOLD) return -1;
        if (blue == Order.FULL_PUSH && red == Order.FULL_PUSH) return 5;
        if (blue == Order.LIMITED_PUSH || red == Order.LIMITED_PUSH) return 3;
        return 2;
    }

    public static String describe(Order order) {
        return switch (order) {
            case HOLD -> "Hold position: logistics or manpower critically low";
            case DEFEND -> "Defend: reinforce the current line";
            case LIMITED_PUSH -> "Limited push: advance cautiously";
            case FULL_PUSH -> "Full offensive: supplies and manpower available";
        };
    }
}

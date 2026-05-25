package com.slg.game.combat;
public class CombatConfig {
    public static final double TICK_INTERVAL = 0.1;
    public static final int INFANTRY_HP = 100, INFANTRY_ATTACK = 20;
    public static final double INFANTRY_ATTACK_SPEED = 1.0, INFANTRY_MOVE_SPEED = 2.0;
    public static final int INFANTRY_RANGE = 1;

    public static final int TANK_HP = 500, TANK_ATTACK = 80;
    public static final double TANK_ATTACK_SPEED = 0.5, TANK_MOVE_SPEED = 1.0;
    public static final int TANK_RANGE = 3;

    public static final int CANNON_HP = 300, CANNON_ATTACK = 40;
    public static final double CANNON_ATTACK_SPEED = 0.8; public static final int CANNON_RANGE = 5;

    public static final int MG_HP = 200, MG_ATTACK = 15;
    public static final double MG_ATTACK_SPEED = 2.0; public static final int MG_RANGE = 4;

    public static final int MORTAR_HP = 400, MORTAR_ATTACK = 100;
    public static final double MORTAR_ATTACK_SPEED = 0.3; public static final int MORTAR_RANGE = 6;

    public static DefenseStats getDefenseStats(int configId, int level) {
        double lv = 1.0 + (level-1)*0.2;
        return switch (configId) {
            case 6 -> new DefenseStats((int)(CANNON_HP*lv), (int)(CANNON_ATTACK*lv), CANNON_ATTACK_SPEED, CANNON_RANGE);
            case 7 -> new DefenseStats((int)(MG_HP*lv), (int)(MG_ATTACK*lv), MG_ATTACK_SPEED, MG_RANGE);
            case 8 -> new DefenseStats((int)(MORTAR_HP*lv), (int)(MORTAR_ATTACK*lv), MORTAR_ATTACK_SPEED, MORTAR_RANGE);
            default -> null;
        };
    }

    public record DefenseStats(int hp, int attack, double attackSpeed, int range) {}
}

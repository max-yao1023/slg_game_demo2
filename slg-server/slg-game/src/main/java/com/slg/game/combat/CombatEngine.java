package com.slg.game.combat;
import com.slg.common.model.BattleResult;
import com.slg.common.model.BattleResult.BattleEvent;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class CombatEngine {

    public BattleResult simulate(int npcBaseId, Map<Integer,Integer> troops, int landingPoint, Map<String,Object> npcBaseConfig) {
        BattleResult result = new BattleResult();
        List<UnitEntity> playerUnits = new ArrayList<>();
        List<DefenseBuilding> defenses = new ArrayList<>();
        float[] landingXs = {1.0f, 4.5f, 8.0f};
        float lx = landingXs[Math.min(landingPoint, 2)], ly = 6.0f;
        int unitId = 1;

        for (var entry : troops.entrySet()) {
            for (int i = 0; i < entry.getValue(); i++) {
                float ox = (float)(Math.random() - 0.5) * 1.5f;
                UnitEntity u = switch (entry.getKey()) {
                    case 1 -> new UnitEntity(unitId, 1, CombatConfig.INFANTRY_HP, CombatConfig.INFANTRY_ATTACK,
                        CombatConfig.INFANTRY_ATTACK_SPEED, CombatConfig.INFANTRY_MOVE_SPEED, CombatConfig.INFANTRY_RANGE, lx+ox, ly);
                    case 2 -> new UnitEntity(unitId, 2, CombatConfig.TANK_HP, CombatConfig.TANK_ATTACK,
                        CombatConfig.TANK_ATTACK_SPEED, CombatConfig.TANK_MOVE_SPEED, CombatConfig.TANK_RANGE, lx+ox, ly);
                    default -> throw new IllegalArgumentException("Unknown troop: " + entry.getKey());
                };
                playerUnits.add(u);
                result.addEvent(new BattleEvent(0, 4, u.getUnitId(), u.getX(), u.getY()));
                unitId++;
            }
        }

        @SuppressWarnings("unchecked")
        var defList = (List<Map<String,Object>>) npcBaseConfig.get("defenses");
        @SuppressWarnings("unchecked")
        var hqPos = (Map<String,Object>) npcBaseConfig.get("hqPosition");
        float hqX = ((Number)hqPos.get("x")).floatValue();
        float hqY = ((Number)hqPos.get("y")).floatValue();

        for (var d : defList)
            defenses.add(new DefenseBuilding((Integer)d.get("configId"), (Integer)d.get("level"),
                ((Number)d.get("gridX")).floatValue(), ((Number)d.get("gridY")).floatValue()));

        DefenseBuilding hq = new DefenseBuilding(1, 1, hqX, hqY);
        hq.hp = 1000; hq.maxHp = 1000;
        defenses.add(hq);

        int frame = 0, maxFrames = 1500;
        while (frame < maxFrames) {
            frame++;
            boolean hasUnits = playerUnits.stream().anyMatch(UnitEntity::isAlive);
            if (!hasUnits || !hq.isAlive()) break;

            for (var unit : playerUnits) {
                if (!unit.isAlive()) continue;
                DefenseBuilding nearest = null;
                float minDist = Float.MAX_VALUE;
                for (var d : defenses) {
                    if (!d.isAlive()) continue;
                    float dist = unit.distanceTo(d.x, d.y);
                    if (dist < minDist) { minDist = dist; nearest = d; }
                }
                if (nearest == null) continue;

                if (minDist <= unit.getRange()) {
                    unit.tickAttackTimer(CombatConfig.TICK_INTERVAL);
                    if (unit.getAttackTimer() >= 1.0 / unit.getAttackSpeed()) {
                        unit.resetAttackTimer();
                        nearest.hp -= unit.getAttack();
                        result.addEvent(new BattleEvent(frame, 1, unit.getUnitId(), nearest.entityId, unit.getAttack()));
                        if (nearest.hp <= 0) { nearest.alive = false; result.addEvent(new BattleEvent(frame, 2, nearest.entityId, nearest.x, nearest.y)); }
                    }
                } else {
                    float dx = nearest.x - unit.getX(), dy = nearest.y - unit.getY();
                    float dist = (float) Math.sqrt(dx*dx+dy*dy);
                    float step = (float)(unit.getMoveSpeed() * CombatConfig.TICK_INTERVAL);
                    unit.setPosition(unit.getX() + dx/dist*step, unit.getY() + dy/dist*step);
                    result.addEvent(new BattleEvent(frame, 0, unit.getUnitId(), unit.getX(), unit.getY()));
                }
            }

            for (var d : defenses) {
                if (!d.isAlive()) continue;
                UnitEntity target = null;
                float minDist = Float.MAX_VALUE;
                for (var u : playerUnits) {
                    if (!u.isAlive()) continue;
                    float dist = d.distanceTo(u.getX(), u.getY());
                    if (dist < minDist) { minDist = dist; target = u; }
                }
                if (target == null || minDist > d.range) continue;
                d.tickAttack(CombatConfig.TICK_INTERVAL);
                if (d.attackTimer >= 1.0 / d.attackSpeed) {
                    d.attackTimer = 0;
                    target.takeDamage(d.attack);
                    result.addEvent(new BattleEvent(frame, 1, d.entityId, target.getUnitId(), d.attack));
                    if (!target.isAlive()) result.addEvent(new BattleEvent(frame, 3, target.getUnitId(), target.getX(), target.getY()));
                }
            }
        }

        result.setResult(hq.isAlive() ? 0 : 1);
        return result;
    }

    private static class DefenseBuilding {
        int configId, entityId, hp, maxHp, attack, range;
        double attackSpeed, attackTimer = 0;
        float x, y; boolean alive = true;
        static int idCounter = 1000;

        DefenseBuilding(int configId, int level, float x, float y) {
            this.configId = configId; this.entityId = idCounter++;
            this.x = x; this.y = y;
            if (configId == 1) { this.hp = 1000 + (level-1)*200; this.maxHp = this.hp; return; }
            var stats = CombatConfig.getDefenseStats(configId, level);
            if (stats != null) {
                this.hp = stats.hp(); this.maxHp = stats.hp();
                this.attack = stats.attack(); this.attackSpeed = stats.attackSpeed();
                this.range = stats.range();
            }
        }

        boolean isAlive() { return alive; }
        float distanceTo(float px, float py) { return (float) Math.sqrt((x-px)*(x-px)+(y-py)*(y-py)); }
        void tickAttack(double dt) { attackTimer += dt; }
    }
}

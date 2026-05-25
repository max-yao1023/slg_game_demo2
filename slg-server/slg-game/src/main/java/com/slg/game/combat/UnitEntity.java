package com.slg.game.combat;
public class UnitEntity {
    private int unitId, troopConfigId, hp, maxHp, attack, range;
    private double attackSpeed, moveSpeed, attackTimer = 0;
    private float x, y, targetX, targetY;
    private boolean alive = true;
    private int targetId = -1;

    public UnitEntity(int uid, int cfgId, int hp, int atk, double atkSpd, double mvSpd, int rng, float x, float y) {
        this.unitId = uid; this.troopConfigId = cfgId;
        this.hp = hp; this.maxHp = hp; this.attack = atk;
        this.attackSpeed = atkSpd; this.moveSpeed = mvSpd; this.range = rng;
        this.x = x; this.y = y; this.targetX = x; this.targetY = y;
    }

    public void takeDamage(int d) { hp -= d; if (hp <= 0) { hp = 0; alive = false; } }
    public boolean isAlive() { return alive; }
    public int getUnitId() { return unitId; }
    public int getTroopConfigId() { return troopConfigId; }
    public int getHp() { return hp; } public int getMaxHp() { return maxHp; }
    public float getX() { return x; } public void setPosition(float x, float y) { this.x = x; this.y = y; }
    public float getY() { return y; }
    public int getRange() { return range; } public int getAttack() { return attack; }
    public double getAttackSpeed() { return attackSpeed; } public double getMoveSpeed() { return moveSpeed; }
    public double getAttackTimer() { return attackTimer; }
    public void resetAttackTimer() { attackTimer = 0; }
    public void tickAttackTimer(double dt) { attackTimer += dt; }
    public int getTargetId() { return targetId; } public void setTargetId(int id) { targetId = id; }
    public float distanceTo(float px, float py) { return (float) Math.sqrt((x-px)*(x-px)+(y-py)*(y-py)); }
}

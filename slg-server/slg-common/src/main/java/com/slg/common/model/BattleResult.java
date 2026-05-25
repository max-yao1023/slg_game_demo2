package com.slg.common.model;
import java.util.ArrayList;
import java.util.List;
public class BattleResult {
    private List<BattleEvent> events = new ArrayList<>();
    private int result, goldReward, woodReward, steelReward, stars;
    public static class BattleEvent {
        private int frame, type, unitId, targetId, damage;
        private float x, y;
        public BattleEvent() {}
        public BattleEvent(int f, int t, int uid, float x, float y) { this.frame=f; this.type=t; this.unitId=uid; this.x=x; this.y=y; }
        public BattleEvent(int f, int t, int uid, int tid, int d) { this.frame=f; this.type=t; this.unitId=uid; this.targetId=tid; this.damage=d; }
        public int getFrame() { return frame; } public void setFrame(int v) { frame=v; }
        public int getType() { return type; } public void setType(int v) { type=v; }
        public int getUnitId() { return unitId; } public void setUnitId(int v) { unitId=v; }
        public int getTargetId() { return targetId; } public void setTargetId(int v) { targetId=v; }
        public float getX() { return x; } public void setX(float v) { x=v; }
        public float getY() { return y; } public void setY(float v) { y=v; }
        public int getDamage() { return damage; } public void setDamage(int v) { damage=v; }
    }
    public List<BattleEvent> getEvents() { return events; } public void setEvents(List<BattleEvent> v) { events=v; }
    public void addEvent(BattleEvent e) { events.add(e); }
    public int getResult() { return result; } public void setResult(int v) { result=v; }
    public int getGoldReward() { return goldReward; } public void setGoldReward(int v) { goldReward=v; }
    public int getWoodReward() { return woodReward; } public void setWoodReward(int v) { woodReward=v; }
    public int getSteelReward() { return steelReward; } public void setSteelReward(int v) { steelReward=v; }
    public int getStars() { return stars; } public void setStars(int v) { stars=v; }
}

package com.slg.common.model;
public class PlayerResources {
    private int gold = 500, wood = 300, steel = 100;
    private int goldPerHour, woodPerHour, steelPerHour;
    public int getGold() { return gold; } public void setGold(int v) { gold = v; }
    public void addGold(int v) { gold += v; }
    public boolean spendGold(int v) { if (gold < v) return false; gold -= v; return true; }
    public int getWood() { return wood; } public void setWood(int v) { wood = v; }
    public void addWood(int v) { wood += v; }
    public boolean spendWood(int v) { if (wood < v) return false; wood -= v; return true; }
    public int getSteel() { return steel; } public void setSteel(int v) { steel = v; }
    public void addSteel(int v) { steel += v; }
    public boolean spendSteel(int v) { if (steel < v) return false; steel -= v; return true; }
    public int getGoldPerHour() { return goldPerHour; } public void setGoldPerHour(int v) { goldPerHour = v; }
    public int getWoodPerHour() { return woodPerHour; } public void setWoodPerHour(int v) { woodPerHour = v; }
    public int getSteelPerHour() { return steelPerHour; } public void setSteelPerHour(int v) { steelPerHour = v; }
}

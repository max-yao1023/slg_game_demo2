package com.slg.common.model;
public class Troop {
    private int configId, count;
    public Troop() {}
    public Troop(int configId, int count) { this.configId = configId; this.count = count; }
    public int getConfigId() { return configId; } public void setConfigId(int v) { configId = v; }
    public int getCount() { return count; } public void setCount(int v) { count = v; }
    public void addCount(int v) { count += v; }
    public boolean spendCount(int v) { if (count < v) return false; count -= v; return true; }
}

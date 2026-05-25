package com.slg.common.model;
public class Building {
    private int id, configId, level, gridX, gridY, status;
    private long finishTime;
    public Building() {}
    public Building(int configId, int gridX, int gridY) {
        this.configId = configId; this.gridX = gridX; this.gridY = gridY;
        this.level = 1; this.status = 0;
    }
    public int getId() { return id; } public void setId(int v) { id = v; }
    public int getConfigId() { return configId; } public void setConfigId(int v) { configId = v; }
    public int getLevel() { return level; } public void setLevel(int v) { level = v; }
    public int getGridX() { return gridX; } public void setGridX(int v) { gridX = v; }
    public int getGridY() { return gridY; } public void setGridY(int v) { gridY = v; }
    public int getStatus() { return status; } public void setStatus(int v) { status = v; }
    public long getFinishTime() { return finishTime; } public void setFinishTime(long v) { finishTime = v; }
}

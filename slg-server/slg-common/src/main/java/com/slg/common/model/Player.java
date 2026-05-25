package com.slg.common.model;
import java.util.List;
import java.util.Map;
public class Player {
    private String playerId, name;
    private int hqLevel;
    private PlayerResources resources = new PlayerResources();
    private List<Building> buildings;
    private Map<Integer, Integer> troops;
    private int highestStageUnlocked;
    private Map<Integer, Integer> stageStars;
    public String getPlayerId() { return playerId; } public void setPlayerId(String v) { playerId = v; }
    public String getName() { return name; } public void setName(String v) { name = v; }
    public int getHqLevel() { return hqLevel; } public void setHqLevel(int v) { hqLevel = v; }
    public PlayerResources getResources() { return resources; } public void setResources(PlayerResources v) { resources = v; }
    public List<Building> getBuildings() { return buildings; } public void setBuildings(List<Building> v) { buildings = v; }
    public Map<Integer, Integer> getTroops() { return troops; } public void setTroops(Map<Integer, Integer> v) { troops = v; }
    public int getHighestStageUnlocked() { return highestStageUnlocked; } public void setHighestStageUnlocked(int v) { highestStageUnlocked = v; }
    public Map<Integer, Integer> getStageStars() { return stageStars; } public void setStageStars(Map<Integer, Integer> v) { stageStars = v; }
}

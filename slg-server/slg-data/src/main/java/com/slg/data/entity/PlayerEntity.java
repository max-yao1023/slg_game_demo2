package com.slg.data.entity;
import jakarta.persistence.*;

@Entity @Table(name="players")
public class PlayerEntity {
    @Id private String playerId;
    private String name;
    private int hqLevel, gold=500, wood=300, steel=100;
    private int goldPerHour, woodPerHour, steelPerHour;

    public PlayerEntity() {}
    public PlayerEntity(String id, String n) { playerId=id; name=n; hqLevel=1; }

    public String getPlayerId() { return playerId; } public void setPlayerId(String v) { playerId=v; }
    public String getName() { return name; } public void setName(String v) { name=v; }
    public int getHqLevel() { return hqLevel; } public void setHqLevel(int v) { hqLevel=v; }
    public int getGold() { return gold; } public void setGold(int v) { gold=v; }
    public int getWood() { return wood; } public void setWood(int v) { wood=v; }
    public int getSteel() { return steel; } public void setSteel(int v) { steel=v; }
    public int getGoldPerHour() { return goldPerHour; } public void setGoldPerHour(int v) { goldPerHour=v; }
    public int getWoodPerHour() { return woodPerHour; } public void setWoodPerHour(int v) { woodPerHour=v; }
    public int getSteelPerHour() { return steelPerHour; } public void setSteelPerHour(int v) { steelPerHour=v; }
}

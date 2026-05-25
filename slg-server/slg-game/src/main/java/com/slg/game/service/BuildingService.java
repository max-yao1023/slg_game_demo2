package com.slg.game.service;
import com.slg.common.model.*;
import com.slg.data.config.GameConfigManager;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class BuildingService {
    private final GameConfigManager configManager;
    public BuildingService(GameConfigManager cm) { this.configManager = cm; }

    public Map.Entry<Boolean, String> buildBuilding(Player player, int configId, int gridX, int gridY) {
        var cfg = configManager.getBuildingConfig(configId);
        if (cfg == null) return Map.entry(false, "Building config not found");
        int unlockHQ = (Integer) cfg.get("unlockHQLevel");
        if (player.getHqLevel() < unlockHQ) return Map.entry(false, "HQ level too low");

        @SuppressWarnings("unchecked")
        var cost = (Map<String, Object>) cfg.get("buildCost");
        var res = player.getResources();
        int g = (Integer) cost.get("gold"), w = (Integer) cost.get("wood"), s = (Integer) cost.get("steel");
        if (!res.spendGold(g)) return Map.entry(false, "Not enough gold");
        if (!res.spendWood(w)) return Map.entry(false, "Not enough wood");
        if (!res.spendSteel(s)) return Map.entry(false, "Not enough steel");

        player.getBuildings().add(new Building(configId, gridX, gridY));
        return Map.entry(true, "");
    }

    public Map.Entry<Boolean, String> upgradeBuilding(Player player, int buildingId) {
        Building target = player.getBuildings().stream().filter(b -> b.getId() == buildingId).findFirst().orElse(null);
        if (target == null) return Map.entry(false, "Building not found");
        var cfg = configManager.getBuildingConfig(target.getConfigId());
        if (target.getLevel() >= (Integer) cfg.get("maxLevel")) return Map.entry(false, "Already max level");

        @SuppressWarnings("unchecked")
        var costs = (List<Map<String, Object>>) cfg.get("upgradeCosts");
        var cost = costs.get(target.getLevel());
        var res = player.getResources();
        if (!res.spendGold((Integer) cost.get("gold"))) return Map.entry(false, "Not enough gold");
        if (!res.spendWood((Integer) cost.get("wood"))) return Map.entry(false, "Not enough wood");
        if (!res.spendSteel((Integer) cost.get("steel"))) return Map.entry(false, "Not enough steel");

        target.setLevel(target.getLevel() + 1);
        if (target.getConfigId() == 1) player.setHqLevel(target.getLevel());
        return Map.entry(true, "");
    }
}

package com.slg.game.service;
import com.slg.common.model.Player;
import com.slg.data.config.GameConfigManager;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class TroopService {
    private final GameConfigManager cm;
    public TroopService(GameConfigManager cm) { this.cm = cm; }

    public Map.Entry<Boolean, String> trainTroops(Player player, int configId, int count) {
        var cfg = cm.getTroopConfig(configId);
        if (cfg == null) return Map.entry(false, "Troop config not found");
        @SuppressWarnings("unchecked")
        var cost = (Map<String, Object>) cfg.get("trainCost");
        var res = player.getResources();
        if (!res.spendGold((Integer) cost.get("gold") * count)) return Map.entry(false, "Not enough gold");
        if (!res.spendWood((Integer) cost.get("wood") * count)) return Map.entry(false, "Not enough wood");
        if (!res.spendSteel((Integer) cost.get("steel") * count)) return Map.entry(false, "Not enough steel");
        player.getTroops().merge(configId, count, Integer::sum);
        return Map.entry(true, "");
    }

    public boolean spendTroops(Player player, Map<Integer,Integer> toSpend) {
        var troops = player.getTroops();
        for (var e : toSpend.entrySet())
            if (troops.getOrDefault(e.getKey(), 0) < e.getValue()) return false;
        for (var e : toSpend.entrySet()) {
            troops.merge(e.getKey(), -e.getValue(), Integer::sum);
            if (troops.get(e.getKey()) <= 0) troops.remove(e.getKey());
        }
        return true;
    }
}

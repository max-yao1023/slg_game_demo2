package com.slg.game.service;
import com.slg.common.model.Player;
import com.slg.data.config.GameConfigManager;
import org.springframework.stereotype.Service;

@Service
public class ResourceService {
    private final GameConfigManager cm;
    public ResourceService(GameConfigManager cm) { this.cm = cm; }

    public void recalculateProduction(Player player) {
        int gold=0, wood=0, steel=0;
        for (var b : player.getBuildings()) {
            var prod = cm.getProduction(b.getConfigId());
            if (prod != null && !prod.isEmpty() && b.getLevel() > 0) {
                int p = prod.get(Math.min(b.getLevel()-1, prod.size()-1));
                switch (b.getConfigId()) { case 2: gold+=p; break; case 3: wood+=p; break; case 4: steel+=p; break; }
            }
        }
        player.getResources().setGoldPerHour(gold);
        player.getResources().setWoodPerHour(wood);
        player.getResources().setSteelPerHour(steel);
    }

    public void tickResources(Player player, long deltaSeconds) {
        var res = player.getResources();
        double hours = deltaSeconds / 3600.0;
        res.addGold((int)(res.getGoldPerHour() * hours));
        res.addWood((int)(res.getWoodPerHour() * hours));
        res.addSteel((int)(res.getSteelPerHour() * hours));
    }
}

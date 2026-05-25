package com.slg.pve;
import com.slg.common.model.BattleResult;
import com.slg.common.model.Player;
import com.slg.data.config.GameConfigManager;
import com.slg.game.combat.CombatEngine;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class PveStageService {
    private final GameConfigManager cm; private final CombatEngine ce;
    private final NpcBaseService nb; private final RewardService rs;

    public PveStageService(GameConfigManager cm, CombatEngine ce, NpcBaseService nb, RewardService rs) {
        this.cm = cm; this.ce = ce; this.nb = nb; this.rs = rs;
    }

    public List<Map<String, Object>> getAllStages() { return cm.getAllPveStages(); }

    public BattleResult startBattle(Player player, int stageId, int landingPoint, Map<Integer,Integer> troops) {
        var stage = cm.getPveStage(stageId);
        if (stage == null) throw new IllegalArgumentException("Stage not found: " + stageId);
        var npcBase = nb.getNpcBaseConfig((Integer)stage.get("npcBaseId"));
        BattleResult result = ce.simulate((Integer)stage.get("npcBaseId"), troops, landingPoint, npcBase);

        if (result.getResult() == 1) {
            int gold = (Integer)stage.get("goldReward");
            int wood = (Integer)stage.get("woodReward");
            int steel = (Integer)stage.get("steelReward");
            rs.applyReward(player, gold, wood, steel);

            long alive = result.getEvents().stream()
                .filter(e -> e.getType() == 3).count();
            long total = player.getTroops().values().stream().mapToInt(Integer::intValue).sum();
            double rate = total > 0 ? 1.0 - (double)alive/total : 0;
            int stars = rate >= 0.8 ? 3 : (rate >= 0.5 ? 2 : 1);

            var stageStars = player.getStageStars();
            int sid = (Integer)stage.get("stageId");
            if (stars > stageStars.getOrDefault(sid, 0)) stageStars.put(sid, stars);

            int totalStars = stageStars.values().stream().mapToInt(Integer::intValue).sum();
            for (var s : cm.getAllPveStages()) {
                int req = (Integer)s.get("starsRequired");
                if ((Integer)s.get("stageId") > player.getHighestStageUnlocked() && totalStars >= req)
                    player.setHighestStageUnlocked((Integer)s.get("stageId"));
            }
            result.setGoldReward(gold); result.setWoodReward(wood);
            result.setSteelReward(steel); result.setStars(stars);
        }
        return result;
    }
}

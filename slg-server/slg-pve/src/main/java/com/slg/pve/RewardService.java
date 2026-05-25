package com.slg.pve;
import com.slg.common.model.Player;
import org.springframework.stereotype.Service;

@Service
public class RewardService {
    public void applyReward(Player player, int gold, int wood, int steel) {
        player.getResources().addGold(gold);
        player.getResources().addWood(wood);
        player.getResources().addSteel(steel);
    }
}

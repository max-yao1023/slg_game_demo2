package com.slg.game.service;
import com.slg.common.model.*;
import com.slg.data.config.GameConfigManager;
import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;
import java.util.*;

@Service
public class PlayerService {
    private final ConcurrentHashMap<String, Player> players = new ConcurrentHashMap<>();
    private final GameConfigManager configManager;
    public PlayerService(GameConfigManager cm) { this.configManager = cm; }

    public Player getOrCreatePlayer(String playerId) {
        return players.computeIfAbsent(playerId, id -> {
            Player p = new Player();
            p.setPlayerId(id);
            p.setName("Player_" + id.substring(0, Math.min(4, id.length())));
            p.setHqLevel(1);
            List<Building> buildings = new ArrayList<>();
            Building hq = new Building(1, 7, 6);
            hq.setLevel(1);
            buildings.add(hq);
            p.setBuildings(buildings);
            p.setTroops(new HashMap<>());
            p.setHighestStageUnlocked(1);
            p.setStageStars(new HashMap<>());
            return p;
        });
    }

    public Player getPlayer(String playerId) { return players.get(playerId); }
}

package com.slg.data.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.util.*;

@Component
public class GameConfigManager {
    private final Map<Integer, Map<String, Object>> buildingConfigs = new HashMap<>();
    private final Map<Integer, Map<String, Object>> troopConfigs = new HashMap<>();
    private final Map<Integer, Map<String, Object>> npcBaseConfigs = new HashMap<>();
    private final List<Map<String, Object>> pveStageConfigs = new ArrayList<>();
    private final ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        loadJson("config/building_config.json").forEach(cfg -> buildingConfigs.put((Integer)cfg.get("id"), cfg));
        loadJson("config/troop_config.json").forEach(cfg -> troopConfigs.put((Integer)cfg.get("id"), cfg));
        loadJson("config/npc_base_config.json").forEach(cfg -> npcBaseConfigs.put((Integer)cfg.get("id"), cfg));
        pveStageConfigs.addAll(loadJson("config/pve_stage_config.json"));
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> loadJson(String path) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
            return mapper.readValue(is, List.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load config: " + path, e);
        }
    }

    public Map<String, Object> getBuildingConfig(int id) { return buildingConfigs.get(id); }
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getUpgradeCosts(int id) { return (List<Map<String, Object>>) buildingConfigs.get(id).get("upgradeCosts"); }
    @SuppressWarnings("unchecked")
    public List<Integer> getUpgradeTimes(int id) { return (List<Integer>) buildingConfigs.get(id).get("upgradeTimes"); }
    @SuppressWarnings("unchecked")
    public List<Integer> getProduction(int id) { return (List<Integer>) buildingConfigs.get(id).get("production"); }
    public Map<String, Object> getTroopConfig(int id) { return troopConfigs.get(id); }
    public Map<String, Object> getNpcBaseConfig(int id) { return npcBaseConfigs.get(id); }
    public List<Map<String, Object>> getAllPveStages() { return pveStageConfigs; }
    public Map<String, Object> getPveStage(int id) {
        return pveStageConfigs.stream().filter(s -> (Integer)s.get("stageId") == id).findFirst().orElse(null);
    }
}

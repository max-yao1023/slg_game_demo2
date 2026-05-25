package com.slg.pve;
import com.slg.data.config.GameConfigManager;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class NpcBaseService {
    private final GameConfigManager cm;
    public NpcBaseService(GameConfigManager cm) { this.cm = cm; }
    public Map<String, Object> getNpcBaseConfig(int id) {
        var c = cm.getNpcBaseConfig(id);
        if (c == null) throw new IllegalArgumentException("NPC base not found: " + id);
        return c;
    }
}

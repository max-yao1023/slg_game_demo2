package com.slg.gateway.dispatcher.handler;
import com.slg.gateway.dispatcher.SessionManager;
import com.slg.gateway.netty.MessageCodec;
import com.slg.common.proto.SlgProto.*;
import com.slg.pve.PveStageService;
import com.slg.game.service.PlayerService;
import com.slg.common.model.Player;
import io.netty.channel.Channel;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class PveHandler {
    private final PveStageService pve; private final PlayerService ps;
    private final SessionManager sm;
    public PveHandler(PveStageService p, PlayerService ps, SessionManager s) { this.pve = p; this.ps = ps; this.sm = s; }

    public void handleGetStages(Channel ch, MessageEnvelope env) {
        try {
            Player player = ps.getPlayer(sm.getPlayerId(ch));
            var resp = GetPveStagesResponse.newBuilder()
                .setProgress(PveProgress.newBuilder().setHighestStageUnlocked(player.getHighestStageUnlocked())
                    .putAllStageStars(player.getStageStars() != null ? player.getStageStars() : Map.of()));
            for (var s : pve.getAllStages())
                resp.addStages(PveStage.newBuilder().setStageId((Integer)s.get("stageId"))
                    .setChapter((Integer)s.get("chapter")).setOrderInChapter((Integer)s.get("order"))
                    .setRecommendHqLevel((Integer)s.get("recommendHQLevel"))
                    .setStarsRequired((Integer)s.get("starsRequired")).setNpcBaseId((Integer)s.get("npcBaseId"))
                    .setGoldReward((Integer)s.get("goldReward")).setWoodReward((Integer)s.get("woodReward"))
                    .setSteelReward((Integer)s.get("steelReward")));
            sm.send(ch, MessageCodec.encode(12, resp.build(), env.getSeqId()));
        } catch (Exception e) {
            sm.send(ch, MessageCodec.encode(12, GetPveStagesResponse.newBuilder()
                .setProgress(PveProgress.getDefaultInstance()).build(), env.getSeqId()));
        }
    }
}

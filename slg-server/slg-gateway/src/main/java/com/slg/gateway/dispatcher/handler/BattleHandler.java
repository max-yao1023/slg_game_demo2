package com.slg.gateway.dispatcher.handler;
import com.slg.gateway.dispatcher.SessionManager;
import com.slg.gateway.netty.MessageCodec;
import com.slg.common.proto.SlgProto.*;
import com.slg.game.service.PlayerService;
import com.slg.pve.PveStageService;
import com.slg.common.model.Player;
import com.slg.common.model.BattleResult;
import com.slg.game.service.TroopService;
import io.netty.channel.Channel;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class BattleHandler {
    private final PlayerService ps; private final PveStageService pve;
    private final TroopService ts; private final SessionManager sm;

    public BattleHandler(PlayerService p, PveStageService pv, TroopService t, SessionManager s) {
        this.ps = p; this.pve = pv; this.ts = t; this.sm = s;
    }

    public void handleStartBattle(Channel ch, MessageEnvelope env) {
        try {
            StartBattleRequest req = StartBattleRequest.parseFrom(env.getMsgBody());
            Player player = ps.getPlayer(sm.getPlayerId(ch));
            Map<Integer,Integer> troopMap = new HashMap<>();
            for (TroopData t : req.getTroopsList()) troopMap.put(t.getConfigId(), t.getCount());
            if (!ts.spendTroops(player, troopMap)) {
                sm.send(ch, MessageCodec.encode(10, StartBattleResponse.newBuilder()
                    .setSuccess(false).setErrorMsg("Insufficient troops").build(), env.getSeqId()));
                return;
            }
            BattleResult result = pve.startBattle(player, req.getStageId(), req.getLandingPoint(), troopMap);
            var resp = StartBattleResponse.newBuilder().setSuccess(true).setResult(result.getResult())
                .setReward(BattleReward.newBuilder().setGold(result.getGoldReward())
                    .setWood(result.getWoodReward()).setSteel(result.getSteelReward()).setStars(result.getStars()));
            for (var e : result.getEvents())
                resp.addEvents(BattleEvent.newBuilder().setFrame(e.getFrame()).setEventType(e.getType())
                    .setUnitId(e.getUnitId()).setTargetId(e.getTargetId()).setX(e.getX()).setY(e.getY()).setDamage(e.getDamage()));
            sm.send(ch, MessageCodec.encode(10, resp.build(), env.getSeqId()));
        } catch (Exception e) {
            sm.send(ch, MessageCodec.encode(10, StartBattleResponse.newBuilder()
                .setSuccess(false).setErrorMsg(e.getMessage()).build(), env.getSeqId()));
        }
    }
}

package com.slg.gateway.dispatcher.handler;
import com.slg.gateway.dispatcher.SessionManager;
import com.slg.gateway.netty.MessageCodec;
import com.slg.common.proto.SlgProto.*;
import com.slg.game.service.BuildingService;
import com.slg.game.service.TroopService;
import com.slg.game.service.PlayerService;
import com.slg.common.model.Player;
import io.netty.channel.Channel;
import org.springframework.stereotype.Component;

@Component
public class BuildingHandler {
    private final BuildingService buildingService;
    private final TroopService troopService;
    private final PlayerService playerService;
    private final SessionManager sm;

    public BuildingHandler(BuildingService bs, TroopService ts, PlayerService ps, SessionManager s) {
        this.buildingService = bs; this.troopService = ts; this.playerService = ps; this.sm = s;
    }

    private PlayerResources resToProto(com.slg.common.model.PlayerResources r) {
        return PlayerResources.newBuilder().setGold(r.getGold()).setWood(r.getWood()).setSteel(r.getSteel()).build();
    }

    public void handleBuild(Channel ch, MessageEnvelope env) {
        try {
            BuildBuildingRequest req = BuildBuildingRequest.parseFrom(env.getMsgBody());
            Player player = playerService.getPlayer(sm.getPlayerId(ch));
            var result = buildingService.buildBuilding(player, req.getConfigId(), req.getGridX(), req.getGridY());
            sm.send(ch, MessageCodec.encode(3,
                BuildBuildingResponse.newBuilder().setSuccess(result.getKey()).setErrorMsg(result.getValue())
                    .setResources(resToProto(player.getResources())).build(), env.getSeqId()));
        } catch (Exception e) {
            sm.send(ch, MessageCodec.encode(3, BuildBuildingResponse.newBuilder()
                .setSuccess(false).setErrorMsg(e.getMessage()).build(), env.getSeqId()));
        }
    }

    public void handleUpgrade(Channel ch, MessageEnvelope env) {
        try {
            UpgradeBuildingRequest req = UpgradeBuildingRequest.parseFrom(env.getMsgBody());
            Player player = playerService.getPlayer(sm.getPlayerId(ch));
            var result = buildingService.upgradeBuilding(player, req.getBuildingId());
            sm.send(ch, MessageCodec.encode(5,
                UpgradeBuildingResponse.newBuilder().setSuccess(result.getKey()).setErrorMsg(result.getValue())
                    .setResources(resToProto(player.getResources())).build(), env.getSeqId()));
        } catch (Exception e) {
            sm.send(ch, MessageCodec.encode(5, UpgradeBuildingResponse.newBuilder()
                .setSuccess(false).setErrorMsg(e.getMessage()).build(), env.getSeqId()));
        }
    }

    public void handleTrainTroop(Channel ch, MessageEnvelope env) {
        try {
            TrainTroopRequest req = TrainTroopRequest.parseFrom(env.getMsgBody());
            Player player = playerService.getPlayer(sm.getPlayerId(ch));
            var result = troopService.trainTroops(player, req.getTroopConfigId(), req.getCount());
            var tb = PlayerTroops.newBuilder();
            player.getTroops().forEach((k,v) -> tb.addTroops(TroopData.newBuilder().setConfigId(k).setCount(v)));
            sm.send(ch, MessageCodec.encode(8,
                TrainTroopResponse.newBuilder().setSuccess(result.getKey()).setErrorMsg(result.getValue())
                    .setTroops(tb).setResources(resToProto(player.getResources())).build(), env.getSeqId()));
        } catch (Exception e) {
            sm.send(ch, MessageCodec.encode(8, TrainTroopResponse.newBuilder()
                .setSuccess(false).setErrorMsg(e.getMessage()).build(), env.getSeqId()));
        }
    }
}

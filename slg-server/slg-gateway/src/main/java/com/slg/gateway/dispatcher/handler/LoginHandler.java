package com.slg.gateway.dispatcher.handler;
import com.slg.gateway.dispatcher.SessionManager;
import com.slg.gateway.netty.MessageCodec;
import com.slg.common.proto.SlgProto.*;
import com.slg.game.service.PlayerService;
import com.slg.common.model.Player;
import io.netty.channel.Channel;
import org.springframework.stereotype.Component;

@Component
public class LoginHandler {
    private final PlayerService playerService;
    private final SessionManager sessionManager;
    public LoginHandler(PlayerService ps, SessionManager sm) { this.playerService = ps; this.sessionManager = sm; }

    public void handleLogin(Channel channel, MessageEnvelope envelope) {
        try {
            LoginRequest req = LoginRequest.parseFrom(envelope.getMsgBody());
            Player player = playerService.getOrCreatePlayer(req.getPlayerId());
            sessionManager.register(req.getPlayerId(), channel);

            LoginResponse.Builder resp = LoginResponse.newBuilder().setSuccess(true)
                .setResources(PlayerResources.newBuilder()
                    .setGold(player.getResources().getGold())
                    .setWood(player.getResources().getWood())
                    .setSteel(player.getResources().getSteel()));
            for (var b : player.getBuildings()) {
                resp.addBuildings(BuildingData.newBuilder()
                    .setId(b.getId()).setConfigId(b.getConfigId())
                    .setLevel(b.getLevel()).setGridX(b.getGridX()).setGridY(b.getGridY()));
            }
            var troops = player.getTroops();
            if (troops != null) {
                PlayerTroops.Builder tb = PlayerTroops.newBuilder();
                troops.forEach((k,v) -> tb.addTroops(TroopData.newBuilder().setConfigId(k).setCount(v)));
                resp.setTroops(tb);
            }
            resp.setPveProgress(PveProgress.newBuilder()
                .setHighestStageUnlocked(player.getHighestStageUnlocked())
                .putAllStageStars(player.getStageStars() != null ? player.getStageStars() : java.util.Map.of()));

            sessionManager.send(channel, MessageCodec.encode(1, resp.build(), envelope.getSeqId()));
        } catch (Exception e) {
            sessionManager.send(channel, MessageCodec.encode(1,
                LoginResponse.newBuilder().setSuccess(false).setErrorMsg(e.getMessage()).build(), envelope.getSeqId()));
        }
    }
}

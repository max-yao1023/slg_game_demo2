package com.slg.gateway.dispatcher;
import com.slg.gateway.netty.MessageCodec;
import com.slg.common.proto.SlgProto.*;
import com.slg.gateway.dispatcher.handler.*;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.BinaryWebSocketFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MessageDispatcher {
    private static final Logger log = LoggerFactory.getLogger(MessageDispatcher.class);
    private final LoginHandler loginHandler;
    private final BuildingHandler buildingHandler;
    private final BattleHandler battleHandler;
    private final PveHandler pveHandler;

    public MessageDispatcher(LoginHandler lh, BuildingHandler bh, BattleHandler ba, PveHandler ph) {
        this.loginHandler = lh; this.buildingHandler = bh;
        this.battleHandler = ba; this.pveHandler = ph;
    }

    public void dispatch(Channel channel, byte[] data) {
        try {
            MessageEnvelope envelope = MessageCodec.decode(data);
            int type = envelope.getMsgType();
            switch (type) {
                case 0:  loginHandler.handleLogin(channel, envelope); break;
                case 2:  buildingHandler.handleBuild(channel, envelope); break;
                case 4:  buildingHandler.handleUpgrade(channel, envelope); break;
                case 7:  buildingHandler.handleTrainTroop(channel, envelope); break;
                case 9:  battleHandler.handleStartBattle(channel, envelope); break;
                case 11: pveHandler.handleGetStages(channel, envelope); break;
                case 13: handleHeartbeat(channel, envelope); break;
                default: log.warn("Unknown msg_type: {}", type);
            }
        } catch (Exception e) { log.error("Dispatch error: {}", e.getMessage()); }
    }

    private void handleHeartbeat(Channel ch, MessageEnvelope env) {
        ch.writeAndFlush(new BinaryWebSocketFrame(Unpooled.wrappedBuffer(
            MessageCodec.encode(14, HeartbeatAck.newBuilder()
                .setServerTime(System.currentTimeMillis()).build(), env.getSeqId()))));
    }
}

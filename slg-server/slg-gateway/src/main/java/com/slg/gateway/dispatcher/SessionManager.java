package com.slg.gateway.dispatcher;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.BinaryWebSocketFrame;
import org.springframework.stereotype.Component;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionManager {
    private final ConcurrentHashMap<String, Channel> playerChannels = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Channel, String> channelPlayers = new ConcurrentHashMap<>();

    public void register(String playerId, Channel channel) {
        playerChannels.put(playerId, channel);
        channelPlayers.put(channel, playerId);
    }

    public void removeSession(Channel channel) {
        String pid = channelPlayers.remove(channel);
        if (pid != null) playerChannels.remove(pid);
    }

    public String getPlayerId(Channel channel) { return channelPlayers.get(channel); }

    public void send(String playerId, byte[] data) {
        Channel ch = playerChannels.get(playerId);
        if (ch != null && ch.isActive())
            ch.writeAndFlush(new BinaryWebSocketFrame(Unpooled.wrappedBuffer(data)));
    }

    public void send(Channel channel, byte[] data) {
        if (channel.isActive())
            channel.writeAndFlush(new BinaryWebSocketFrame(Unpooled.wrappedBuffer(data)));
    }
}

package com.slg.gateway.netty;
import com.slg.gateway.dispatcher.MessageDispatcher;
import com.slg.gateway.dispatcher.SessionManager;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@ChannelHandler.Sharable
public class WebSocketHandler extends SimpleChannelInboundHandler<WebSocketFrame> {
    private static final Logger log = LoggerFactory.getLogger(WebSocketHandler.class);
    private final MessageDispatcher dispatcher;
    private final SessionManager sessionManager;

    public WebSocketHandler(MessageDispatcher d, SessionManager s) {
        this.dispatcher = d; this.sessionManager = s;
    }

    @Override public void channelActive(ChannelHandlerContext ctx) {
        log.info("Client connected: {}", ctx.channel().remoteAddress());
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, WebSocketFrame frame) {
        if (frame instanceof PingWebSocketFrame) {
            ctx.channel().writeAndFlush(new PongWebSocketFrame(frame.content().retain()));
            return;
        }
        if (!(frame instanceof BinaryWebSocketFrame)) return;
        byte[] data = new byte[frame.content().readableBytes()];
        frame.content().readBytes(data);
        dispatcher.dispatch(ctx.channel(), data);
    }

    @Override public void channelInactive(ChannelHandlerContext ctx) {
        sessionManager.removeSession(ctx.channel());
        log.info("Client disconnected");
    }

    @Override public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("WebSocket error: {}", cause.getMessage());
        ctx.close();
    }
}

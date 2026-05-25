package com.slg.gateway.netty;
import com.google.protobuf.InvalidProtocolBufferException;
import com.slg.common.proto.SlgProto.MessageEnvelope;

public class MessageCodec {
    public static MessageEnvelope decode(byte[] data) {
        try { return MessageEnvelope.parseFrom(data); }
        catch (InvalidProtocolBufferException e) { throw new RuntimeException("Decode failed", e); }
    }

    public static byte[] encode(int msgType, com.google.protobuf.GeneratedMessageV3 body, int seqId) {
        return MessageEnvelope.newBuilder()
            .setMsgType(msgType).setMsgBody(body.toByteString()).setSeqId(seqId)
            .build().toByteArray();
    }
}

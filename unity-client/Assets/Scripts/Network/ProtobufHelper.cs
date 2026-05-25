using Google.Protobuf;

public static class ProtobufHelper
{
    public static byte[] Envelope(int msgType, IMessage body, int seqId = 0)
    {
        return new Slg.Proto.MessageEnvelope
        {
            MsgType = msgType,
            MsgBody = body.ToByteString(),
            SeqId = seqId
        }.ToByteArray();
    }

    public static Slg.Proto.MessageEnvelope Decode(byte[] data)
        => Slg.Proto.MessageEnvelope.Parser.ParseFrom(data);
}

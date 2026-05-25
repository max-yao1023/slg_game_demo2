using UnityEngine;

public class MessageDispatcher : MonoBehaviour
{
    private WebSocketClient ws; private GameManager gm;

    void Start()
    {
        ws = GetComponent<WebSocketClient>();
        gm = GetComponent<GameManager>();
        ws.OnMessageReceived += OnMessage;
    }

    void OnMessage(byte[] data)
    {
        var env = ProtobufHelper.Decode(data);
        var body = env.MsgBody;
        switch (env.MsgType)
        {
            case 1:  gm.OnLoginResponse(Slg.Proto.LoginResponse.Parser.ParseFrom(body)); break;
            case 3:  gm.OnBuildResponse(Slg.Proto.BuildBuildingResponse.Parser.ParseFrom(body)); break;
            case 5:  gm.OnUpgradeResponse(Slg.Proto.UpgradeBuildingResponse.Parser.ParseFrom(body)); break;
            case 6:  gm.OnResourceSync(Slg.Proto.ResourceSync.Parser.ParseFrom(body)); break;
            case 8:  gm.OnTrainResponse(Slg.Proto.TrainTroopResponse.Parser.ParseFrom(body)); break;
            case 10: gm.OnBattleResponse(Slg.Proto.StartBattleResponse.Parser.ParseFrom(body)); break;
            case 12: gm.OnPveStagesResponse(Slg.Proto.GetPveStagesResponse.Parser.ParseFrom(body)); break;
            default: Debug.Log("[Dispatch] Unknown type: " + env.MsgType); break;
        }
    }
}

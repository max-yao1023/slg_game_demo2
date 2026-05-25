using UnityEngine;
using System.Collections.Generic;

public class GameManager : MonoBehaviour
{
    public static GameManager Instance { get; private set; }
    private WebSocketClient ws;
    private Slg.Proto.LoginResponse playerData;
    private Slg.Proto.PlayerResources resources;
    private List<Slg.Proto.BuildingData> buildings = new List<Slg.Proto.BuildingData>();
    private Dictionary<int,int> troops = new Dictionary<int,int>();
    private List<Slg.Proto.PveStage> pveStages = new List<Slg.Proto.PveStage>();
    private Slg.Proto.PveProgress pveProgress;

    public Slg.Proto.PlayerResources Resources => resources;
    public List<Slg.Proto.BuildingData> Buildings => buildings;
    public Dictionary<int,int> Troops => troops;

    void Awake() { Instance = this; ws = GetComponent<WebSocketClient>(); }
    void Start() { ws.Connect(); Invoke(nameof(DoLogin), 1.0f); }

    void DoLogin() => ws.Send(ProtobufHelper.Envelope(0, new Slg.Proto.LoginRequest
        { PlayerId = "player_001", Token = "test_token" }));

    public void RequestBuild(int cfgId, int gx, int gy) => ws.Send(ProtobufHelper.Envelope(2,
        new Slg.Proto.BuildBuildingRequest { ConfigId = cfgId, GridX = gx, GridY = gy }));
    public void RequestUpgrade(int id) => ws.Send(ProtobufHelper.Envelope(4,
        new Slg.Proto.UpgradeBuildingRequest { BuildingId = id }));
    public void RequestTrainTroop(int cfgId, int cnt) => ws.Send(ProtobufHelper.Envelope(7,
        new Slg.Proto.TrainTroopRequest { TroopConfigId = cfgId, Count = cnt }));

    public void RequestBattle(int stageId, int lp, Dictionary<int,int> sel)
    {
        var req = new Slg.Proto.StartBattleRequest { StageId = stageId, LandingPoint = lp };
        foreach (var t in sel) req.Troops.Add(new Slg.Proto.TroopData { ConfigId = t.Key, Count = t.Value });
        ws.Send(ProtobufHelper.Envelope(9, req));
    }

    public void RequestPveStages() => ws.Send(ProtobufHelper.Envelope(11, new Slg.Proto.GetPveStagesRequest()));

    public void OnLoginResponse(Slg.Proto.LoginResponse resp)
    {
        if (!resp.Success) { Debug.LogError("Login failed"); return; }
        resources = resp.Resources; buildings.Clear(); buildings.AddRange(resp.Buildings);
        troops.Clear(); foreach (var t in resp.Troops.Troops) troops[t.ConfigId] = t.Count;
        pveProgress = resp.PveProgress;
        UnityEngine.SceneManagement.SceneManager.LoadScene("MainIslandScene");
    }

    public void OnBuildResponse(Slg.Proto.BuildBuildingResponse resp) { if (resp.Success) { buildings.Add(resp.Building); resources = resp.Resources; } }
    public void OnUpgradeResponse(Slg.Proto.UpgradeBuildingResponse resp) { if (resp.Success) resources = resp.Resources; }
    public void OnResourceSync(Slg.Proto.ResourceSync sync) { resources = sync.Resources; }
    public void OnTrainResponse(Slg.Proto.TrainTroopResponse resp) { if (resp.Success) { troops.Clear(); foreach (var t in resp.Troops.Troops) troops[t.ConfigId] = t.Count; resources = resp.Resources; } }

    public void OnBattleResponse(Slg.Proto.StartBattleResponse resp)
    {
        if (!resp.Success) return;
        BattleDataStore.Events = resp.Events; BattleDataStore.Result = resp.Result;
        BattleDataStore.Reward = resp.Reward;
        UnityEngine.SceneManagement.SceneManager.LoadScene("BattleScene");
    }

    public void OnPveStagesResponse(Slg.Proto.GetPveStagesResponse resp)
    {
        pveStages.Clear(); pveStages.AddRange(resp.Stages); pveProgress = resp.Progress;
        UnityEngine.SceneManagement.SceneManager.LoadScene("PveMapScene");
    }

    public List<Slg.Proto.PveStage> GetPveStages() => pveStages;
    public Slg.Proto.PveProgress GetPveProgress() => pveProgress;
}

public static class BattleDataStore
{
    public static Google.Protobuf.Collections.RepeatedField<Slg.Proto.BattleEvent> Events;
    public static int Result;
    public static Slg.Proto.BattleReward Reward;
}

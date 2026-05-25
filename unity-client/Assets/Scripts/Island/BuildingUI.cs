using UnityEngine;
using UnityEngine.UI;
using System.Linq;

public class BuildingUI : MonoBehaviour
{
    public static BuildingUI Instance { get; private set; }
    public GameObject panel;
    public Text nameText, levelText, costText;
    public Button upgradeBtn, closeBtn;
    private int currentId;
    void Awake() { Instance = this; panel.SetActive(false); }

    public void ShowBuildingPanel(int buildingId, int configId)
    {
        currentId = buildingId;
        string[] names = {"","司令部","金矿","木材厂","钢厂","兵营","加农炮","机枪塔","迫击炮","研究院"};
        nameText.text = configId < names.Length ? names[configId] : "未知";
        var b = GameManager.Instance.Buildings.FirstOrDefault(x => x.Id == buildingId);
        levelText.text = "Lv." + (b?.Level ?? 1);
        panel.SetActive(true);
    }

    public void OnUpgrade() { GameManager.Instance.RequestUpgrade(currentId); panel.SetActive(false); }
    public void OnClose() { panel.SetActive(false); }
}

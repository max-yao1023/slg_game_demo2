using UnityEngine;
using UnityEngine.UI;

public class BattleUI : MonoBehaviour
{
    public static BattleUI Instance { get; private set; }
    public GameObject resultPanel;
    public Text resultText, rewardText;
    public Button continueBtn;

    void Awake() { Instance = this; resultPanel.SetActive(false); }
    void Start() { if (continueBtn) continueBtn.onClick.AddListener(() => UnityEngine.SceneManagement.SceneManager.LoadScene("MainIslandScene")); }

    public void ShowResult(int result, Slg.Proto.BattleReward reward)
    {
        resultPanel.SetActive(true);
        resultText.text = result == 1 ? "胜利!" : "失败";
        if (reward != null) rewardText.text = $"金币: +{reward.Gold}\n木材: +{reward.Wood}\n钢材: +{reward.Steel}\n星级: {reward.Stars}";
    }
}

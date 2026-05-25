using UnityEngine;
using UnityEngine.UI;
using System.Collections.Generic;

public class StageNodeUI : MonoBehaviour
{
    public Text nameText, levelText, starsText;
    public GameObject lockIcon;
    public Button button;
    private Slg.Proto.PveStage data;

    public void Setup(Slg.Proto.PveStage stage, int stars, bool unlocked)
    {
        data = stage;
        nameText.text = $"第{stage.Chapter}-{stage.OrderInChapter}关";
        levelText.text = $"推荐等级 {stage.RecommendHqLevel}";
        starsText.text = new string('\u2605', stars) + new string('\u2606', 3 - stars);
        lockIcon.SetActive(!unlocked);
        button.interactable = unlocked;
        button.onClick.AddListener(() =>
        {
            var troops = new Dictionary<int,int>{ {1,5}, {2,1} };
            GameManager.Instance.RequestBattle(data.StageId, 1, troops);
        });
    }
}

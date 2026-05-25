using UnityEngine;
using UnityEngine.UI;

public class ResourceBarUI : MonoBehaviour
{
    public Text goldText, woodText, steelText;
    public Text goldRateText, woodRateText, steelRateText;

    void Update()
    {
        var r = GameManager.Instance.Resources;
        if (r == null) return;
        goldText.text = r.Gold.ToString();
        woodText.text = r.Wood.ToString();
        steelText.text = r.Steel.ToString();
        goldRateText.text = "(+" + r.GoldPerHour + "/h)";
        woodRateText.text = "(+" + r.WoodPerHour + "/h)";
        steelRateText.text = "(+" + r.SteelPerHour + "/h)";
    }
}

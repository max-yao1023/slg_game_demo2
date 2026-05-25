using UnityEngine;
using System.Collections.Generic;

public class PveMapController : MonoBehaviour
{
    public GameObject stageNodePrefab;
    public Transform parent;
    public float spacing = 80f;

    void Start()
    {
        var stages = GameManager.Instance.GetPveStages();
        var progress = GameManager.Instance.GetPveProgress();
        if (stages == null) { GameManager.Instance.RequestPveStages(); return; }
        for (int i = 0; i < stages.Count; i++)
        {
            var s = stages[i];
            var go = Instantiate(stageNodePrefab, parent);
            go.transform.localPosition = new Vector3(0, -i * spacing, 0);
            int stars = progress != null && progress.StageStars.ContainsKey(s.StageId) ? progress.StageStars[s.StageId] : 0;
            go.GetComponent<StageNodeUI>().Setup(s, stars, s.StageId <= progress.HighestStageUnlocked);
        }
    }
}

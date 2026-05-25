using UnityEngine;
using System.Collections;
using System.Collections.Generic;

public class BattleController : MonoBehaviour
{
    public GameObject infantryPrefab, tankPrefab;
    public GameObject cannonPrefab, mgPrefab, mortarPrefab;
    private Dictionary<int, GameObject> units = new Dictionary<int, GameObject>();
    private List<Slg.Proto.BattleEvent> events;
    private int eventIndex = 0;
    public float frameInterval = 0.1f;
    private float timer = 0;
    private bool playing = true;

    void Start()
    {
        events = new List<Slg.Proto.BattleEvent>(BattleDataStore.Events);
    }

    void Update()
    {
        if (!playing || eventIndex >= events.Count) return;
        timer += Time.deltaTime;
        while (timer >= frameInterval)
        {
            timer -= frameInterval;
            while (eventIndex < events.Count && events[eventIndex].Frame == (int)(timer / frameInterval))
            {
                var e = events[eventIndex];
                switch (e.EventType)
                {
                    case 0: if (units.TryGetValue(e.UnitId, out var mu)) mu.transform.position = new Vector3(e.X, e.Y, 0); break;
                    case 1: if (units.TryGetValue(e.UnitId, out var au)) StartCoroutine(Flash(au)); if (units.TryGetValue(e.TargetId, out var tu)) StartCoroutine(Flash(tu)); break;
                    case 2: if (units.TryGetValue(e.UnitId, out var du)) { StartCoroutine(FadeOut(du)); units.Remove(e.UnitId); } break;
                    case 3: if (units.TryGetValue(e.UnitId, out var xu)) { Destroy(xu); units.Remove(e.UnitId); } break;
                    case 4: var go = Instantiate(e.UnitId >= 1000 ? cannonPrefab : infantryPrefab, new Vector3(e.X, e.Y, 0), Quaternion.identity); units[e.UnitId] = go; break;
                }
                eventIndex++;
            }
        }
    }

    IEnumerator Flash(GameObject go)
    {
        var sr = go.GetComponent<SpriteRenderer>();
        if (sr == null) yield break;
        sr.color = Color.red; yield return new WaitForSeconds(0.05f); sr.color = Color.white;
    }

    IEnumerator FadeOut(GameObject go)
    {
        var sr = go.GetComponent<SpriteRenderer>();
        for (float t = 0; t < 0.3f; t += Time.deltaTime)
        { if (sr) sr.color = new Color(1,1,1,1-t/0.3f); yield return null; }
        Destroy(go);
    }
}

using UnityEngine;
using UnityEngine.Tilemaps;
using System.Collections.Generic;

public class IslandGrid : MonoBehaviour
{
    public Tilemap groundTilemap;
    public Tilemap buildingTilemap;
    public int gridWidth = 15, gridHeight = 15;

    [System.Serializable]
    public class BuildingMapping { public int configId; public Sprite[] levelSprites; public Vector2Int gridSize = Vector2Int.one; }

    public BuildingMapping[] mappings;
    private Dictionary<int,BuildingMapping> mapDict;
    public GameObject buildingPrefab;

    [System.Serializable]
    public class PlacedBuilding { public int instanceId, configId, level; public Vector3Int gridPos; public GameObject obj; }
    public List<PlacedBuilding> placedBuildings = new List<PlacedBuilding>();

    void Start()
    {
        mapDict = new Dictionary<int, BuildingMapping>();
        foreach (var m in mappings) mapDict[m.configId] = m;
        foreach (var b in GameManager.Instance.Buildings)
            PlaceBuilding(b.ConfigId, b.Level, new Vector3Int(b.GridX, b.GridY, 0), b.Id);
    }

    public void PlaceBuilding(int configId, int level, Vector3Int gridPos, int instanceId)
    {
        if (!mapDict.TryGetValue(configId, out var m)) return;
        Vector3 wp = groundTilemap.CellToWorld(gridPos) + new Vector3(m.gridSize.x*0.5f, m.gridSize.y*0.5f, 0);
        var go = Instantiate(buildingPrefab, wp, Quaternion.identity, transform);
        var sr = go.GetComponent<SpriteRenderer>();
        sr.sprite = m.levelSprites[Mathf.Clamp(level-1, 0, m.levelSprites.Length-1)];
        go.transform.localScale = new Vector3(m.gridSize.x, m.gridSize.y, 1);
        go.AddComponent<BoxCollider2D>();
        var click = go.AddComponent<BuildingClickHandler>();
        click.Setup(instanceId, configId);
        placedBuildings.Add(new PlacedBuilding { instanceId = instanceId, configId = configId, level = level, gridPos = gridPos, obj = go });
    }
}

public class BuildingClickHandler : MonoBehaviour
{
    private int id, configId;
    public void Setup(int i, int c) { id = i; configId = c; }
    void OnMouseDown() => BuildingUI.Instance.ShowBuildingPanel(id, configId);
}

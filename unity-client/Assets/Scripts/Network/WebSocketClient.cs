using System;
using System.Collections.Concurrent;
using System.Net.WebSockets;
using System.Threading;
using System.Threading.Tasks;
using UnityEngine;

public class WebSocketClient : MonoBehaviour
{
    private ClientWebSocket ws;
    private CancellationTokenSource cts;
    private ConcurrentQueue<byte[]> messageQueue = new ConcurrentQueue<byte[]>();
    public event Action<byte[]> OnMessageReceived;
    public event Action OnConnected, OnDisconnected;
    private string url = "ws://localhost:8888/ws";

    public async void Connect(string serverUrl = null)
    {
        if (serverUrl != null) url = serverUrl;
        ws = new ClientWebSocket();
        cts = new CancellationTokenSource();
        try
        {
            await ws.ConnectAsync(new Uri(url), cts.Token);
            Debug.Log("[WS] Connected");
            OnConnected?.Invoke();
            ReceiveLoop();
        }
        catch (Exception e) { Debug.LogError("[WS] Failed: " + e.Message); }
    }

    private async void ReceiveLoop()
    {
        var buffer = new byte[8192];
        while (ws.State == WebSocketState.Open && !cts.IsCancellationRequested)
        {
            var result = await ws.ReceiveAsync(new ArraySegment<byte>(buffer), cts.Token);
            if (result.MessageType == WebSocketMessageType.Close) { OnDisconnected?.Invoke(); break; }
            if (result.MessageType == WebSocketMessageType.Binary)
            {
                byte[] data = new byte[result.Count];
                Array.Copy(buffer, data, result.Count);
                messageQueue.Enqueue(data);
            }
        }
    }

    public async void Send(byte[] data)
    {
        if (ws.State != WebSocketState.Open) return;
        try { await ws.SendAsync(new ArraySegment<byte>(data), WebSocketMessageType.Binary, true, cts.Token); }
        catch (Exception e) { Debug.LogError("[WS] Send failed: " + e.Message); }
    }

    void Update() { while (messageQueue.TryDequeue(out var data)) OnMessageReceived?.Invoke(data); }
    void OnDestroy() { cts?.Cancel(); ws?.Dispose(); }
}

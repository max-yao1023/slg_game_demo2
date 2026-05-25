package com.slg.gateway.config;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "slg.netty")
public class NettyConfig {
    private int port = 8888;
    private int bossThreads = 1;
    private int workerThreads = 4;
    public int getPort() { return port; } public void setPort(int v) { port = v; }
    public int getBossThreads() { return bossThreads; } public void setBossThreads(int v) { bossThreads = v; }
    public int getWorkerThreads() { return workerThreads; } public void setWorkerThreads(int v) { workerThreads = v; }
}

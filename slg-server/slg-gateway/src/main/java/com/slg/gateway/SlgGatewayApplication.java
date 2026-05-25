package com.slg.gateway;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.slg.gateway", "com.slg.game", "com.slg.pve", "com.slg.data"})
public class SlgGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(SlgGatewayApplication.class, args);
    }
}

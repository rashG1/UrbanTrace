package org.freebyzone.urbantrace;

import org.freebyzone.urbantrace.simulation.SimulationConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(SimulationConfig.class)
public class UrbanTraceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UrbanTraceApplication.class, args);
    }
}

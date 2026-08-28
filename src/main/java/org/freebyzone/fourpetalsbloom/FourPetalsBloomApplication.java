package org.freebyzone.fourpetalsbloom;

import org.freebyzone.fourpetalsbloom.simulation.SimulationConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(SimulationConfig.class)
public class FourPetalsBloomApplication {

    public static void main(String[] args) {
        SpringApplication.run(FourPetalsBloomApplication.class, args);
    }
}

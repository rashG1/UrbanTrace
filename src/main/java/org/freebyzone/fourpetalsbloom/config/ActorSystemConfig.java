package org.freebyzone.fourpetalsbloom.config;

import jakarta.annotation.PreDestroy;
import org.apache.pekko.actor.typed.ActorSystem;
import org.apache.pekko.actor.typed.SpawnProtocol;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ActorSystemConfig {

    private ActorSystem<SpawnProtocol.Command> actorSystem;

    @Bean
    public ActorSystem<SpawnProtocol.Command> cityActorSystem() {
        this.actorSystem = ActorSystem.create(SpawnProtocol.create(), "four-petals-bloom");
        return this.actorSystem;
    }

    @PreDestroy
    public void shutdown() {
        if (actorSystem != null) {
            actorSystem.terminate();
        }
    }
}

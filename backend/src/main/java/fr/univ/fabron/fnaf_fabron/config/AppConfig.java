package fr.univ.fabron.fnaf_fabron.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class AppConfig {

    /** Injectée plutôt qu'appelée directement, pour que les tests puissent avancer le temps. */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}

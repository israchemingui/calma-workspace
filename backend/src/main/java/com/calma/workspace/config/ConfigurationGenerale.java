package com.calma.workspace.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
@EnableConfigurationProperties(ReservationProperties.class)
public class ConfigurationGenerale {

    /** Horloge injectée pour pouvoir fixer « maintenant » dans les tests. */
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}

package com.calma.workspace.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "calma")
public class CalmaProperties {
    private Jwt jwt = new Jwt();
    private GerantInitial gerantInitial = new GerantInitial();

    @Data
    public static class Jwt {
        private String secret;
        private long dureeValidite;
    }

    @Data
    public static class GerantInitial {
        private String email;
        private String motDePasse;
    }
}
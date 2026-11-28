package com.calma.workspace.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param secret        clé HMAC encodée en Base64 (au moins 256 bits)
 * @param dureeValidite durée de validité du jeton, en secondes
 */
@ConfigurationProperties(prefix = "calma.jwt")
public record JwtProperties(String secret, long dureeValidite) {
}

package com.seguridad.ciudadana.security;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("seguridad.jwt")
public record JwtProperties(String emisor, String secreto, Duration expiracion, String cookieNombre, boolean cookieSegura) {
    public JwtProperties {
        if (emisor == null || emisor.isBlank()) emisor = "seguridad-ciudadana";
        if (secreto == null) secreto = "";
        if (expiracion == null) expiracion = Duration.ofMinutes(30);
        if (cookieNombre == null || cookieNombre.isBlank()) cookieNombre = "SEGURIDAD_TOKEN";
    }
}

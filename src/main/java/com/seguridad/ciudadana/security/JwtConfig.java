package com.seguridad.ciudadana.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

@Configuration
public class JwtConfig {

    private final SecretKey claveSecreta;

    public JwtConfig(@Value("${seguridad.jwt.secreto:}") String secretoConfigurado) {
        byte[] bytes;
        if (secretoConfigurado != null && !secretoConfigurado.isBlank()) {
            byte[] raw = secretoConfigurado.getBytes(StandardCharsets.UTF_8);
            bytes = raw.length >= 32 ? raw : padKey(raw);
        } else {
            bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
        }
        this.claveSecreta = new SecretKeySpec(bytes, "HmacSHA256");
    }

    private byte[] padKey(byte[] raw) {
        byte[] padded = new byte[32];
        for (int i = 0; i < padded.length; i++) padded[i] = raw[i % raw.length];
        return padded;
    }

    @Bean SecretKey secretKey() { return claveSecreta; }

    @Bean JwtEncoder jwtEncoder(SecretKey secretKey) { return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey)); }

    @Bean JwtDecoder jwtDecoder(SecretKey secretKey) {
        return NimbusJwtDecoder.withSecretKey(secretKey).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String rol = jwt.getClaimAsString("rol");
            if (rol == null || rol.isBlank()) return List.of();
            return List.of(new SimpleGrantedAuthority(rol.startsWith("ROLE_") ? rol : "ROLE_" + rol));
        });
        return converter;
    }
}

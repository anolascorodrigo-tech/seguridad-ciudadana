package com.seguridad.ciudadana.security;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final String emisor;
    private final Duration duracion;

    public JwtService(JwtEncoder encoder,
                      @Value("${seguridad.jwt.emisor:seguridad-ciudadana}") String emisor,
                      @Value("${seguridad.jwt.expiracion:30m}") Duration duracion) {
        this.encoder = encoder;
        this.emisor = emisor;
        this.duracion = duracion;
    }

    public TokenEmitido emitir(Authentication autenticacion) {
        Instant ahora = Instant.now();
        Instant expira = ahora.plus(duracion);

        List<String> roles = autenticacion.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.startsWith("ROLE_") ? a.substring(5) : a)
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(emisor)
                .subject(autenticacion.getName())
                .issuedAt(ahora)
                .expiresAt(expira)
                .claim("rol", roles.isEmpty() ? "USER" : roles.get(0))
                .claim("roles", roles)
                .build();

        String token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new TokenEmitido(token, ahora, expira, roles);
    }
}

package com.seguridad.ciudadana.security;

import java.time.Instant;
import java.util.List;

public record TokenEmitido(String token, String tipo, Instant emitidoEn, Instant expiraEn, List<String> roles) {
    public TokenEmitido(String token, Instant emitidoEn, Instant expiraEn, List<String> roles) {
        this(token, "Bearer", emitidoEn, expiraEn, roles);
    }
}

package com.seguridad.ciudadana.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class TokenInspector {

    public record Inspeccion(
            boolean valido, String motivo, String tokenRaw,
            String encabezadoBase64Url, String cargaBase64Url, String firmaBase64Url,
            String encabezadoJson, String cargaJson,
            String sujeto, String rol, String emisor,
            Instant emitidoEn, Instant expiraEn, long segundosRestantes,
            String tokenAlterado, boolean alteracionRechazada) {}

    private final SecretKey secretKey;
    private final ObjectMapper mapper;

    public TokenInspector(SecretKey secretKey) {
        this.secretKey = secretKey;
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    public Inspeccion inspeccionar(Jwt jwt) {
        return inspeccionar(jwt != null ? jwt.getTokenValue() : null);
    }

    public Inspeccion inspeccionar(String token) {
        if (token == null || token.isBlank()) return null;
        String[] partes = token.split("\\.");
        String headerB64 = partes.length > 0 ? partes[0] : "";
        String payloadB64 = partes.length > 1 ? partes[1] : "";
        String sigB64 = partes.length > 2 ? partes[2] : "";

        String headerJson = decodificarJsonBonito(headerB64);
        String payloadJson = decodificarJsonBonito(payloadB64);
        Map<String, Object> claims = parsearMapa(payloadJson);

        String sujeto = claims.get("sub") != null ? String.valueOf(claims.get("sub")) : "";
        String rol = claims.get("rol") != null ? String.valueOf(claims.get("rol")) : "";
        String emisor = claims.get("iss") != null ? String.valueOf(claims.get("iss")) : "";

        Instant emitido = aInstant(claims.get("iat"));
        Instant expira = aInstant(claims.get("exp"));
        long restantes = expira != null ? Math.max(0, expira.getEpochSecond() - Instant.now().getEpochSecond()) : 0;

        String alterado = construirTokenAlterado(partes);
        boolean alteracionRechazada = alterado != null && !firmaValida(alterado);
        boolean valido = partes.length == 3 && firmaValida(token) && (expira == null || expira.isAfter(Instant.now()));
        String motivo = valido ? "Firma HMAC-SHA256 valida y token vigente"
                : (expira != null && !expira.isAfter(Instant.now()) ? "Token expirado" : "Firma invalida");

        return new Inspeccion(valido, motivo, token, headerB64, payloadB64, sigB64,
                headerJson, payloadJson, sujeto, rol, emisor, emitido, expira, restantes, alterado, alteracionRechazada);
    }

    private String decodificarJsonBonito(String b64Url) {
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(b64Url);
            return mapper.writeValueAsString(mapper.readValue(decoded, Object.class));
        } catch (Exception e) { return "{}"; }
    }

    private Map<String, Object> parsearMapa(String json) {
        try { return mapper.readValue(json, new TypeReference<>() {}); }
        catch (Exception e) { return Map.of(); }
    }

    private Instant aInstant(Object v) {
        return (v instanceof Number n) ? Instant.ofEpochSecond(n.longValue()) : null;
    }

    private String construirTokenAlterado(String[] partes) {
        if (partes.length != 3) return null;
        try {
            Map<String, Object> claims = mapper.readValue(Base64.getUrlDecoder().decode(partes[1]), new TypeReference<>() {});
            claims.put("rol", "ADMIN");
            String nuevoPayloadB64 = Base64.getUrlEncoder().withoutPadding().encodeToString(mapper.writeValueAsBytes(claims));
            return partes[0] + "." + nuevoPayloadB64 + "." + partes[2];
        } catch (Exception e) { return null; }
    }

    public boolean firmaValida(String token) {
        String[] partes = token.split("\\.");
        if (partes.length != 3) return false;
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKey);
            byte[] esperada = mac.doFinal((partes[0] + "." + partes[1]).getBytes(StandardCharsets.UTF_8));
            return MessageDigest.isEqual(esperada, Base64.getUrlDecoder().decode(partes[2]));
        } catch (Exception e) { return false; }
    }
}

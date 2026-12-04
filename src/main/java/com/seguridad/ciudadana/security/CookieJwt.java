package com.seguridad.ciudadana.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class CookieJwt {

    private final String nombreCookie;
    private final boolean segura;
    private final Duration maxAge;

    public CookieJwt(@Value("${seguridad.jwt.cookie-nombre:SEGURIDAD_TOKEN}") String nombreCookie,
                     @Value("${seguridad.jwt.cookie-segura:false}") boolean segura,
                     @Value("${seguridad.jwt.expiracion:30m}") Duration maxAge) {
        this.nombreCookie = nombreCookie;
        this.segura = segura;
        this.maxAge = maxAge;
    }

    public void guardar(HttpServletResponse response, String token) {
        ResponseCookie cookie = ResponseCookie.from(nombreCookie, token)
                .httpOnly(true).secure(segura).path("/").maxAge(maxAge).sameSite("Lax").build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    public void borrar(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(nombreCookie, "")
                .httpOnly(true).secure(segura).path("/").maxAge(Duration.ZERO).sameSite("Lax").build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    public String leer(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if (nombreCookie.equals(c.getName())) return c.getValue();
        }
        return null;
    }
}

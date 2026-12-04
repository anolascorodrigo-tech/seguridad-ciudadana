package com.seguridad.ciudadana.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtCookieFilter extends OncePerRequestFilter {

    public static final String TOKEN_RECHAZADO = "SEGURIDAD_TOKEN_RECHAZADO";

    private final CookieJwt cookieJwt;
    private final JwtDecoder jwtDecoder;
    private final JwtAuthenticationConverter converter;
    private final SecurityContextRepository contextRepository;

    public JwtCookieFilter(CookieJwt cookieJwt, JwtDecoder jwtDecoder,
                           JwtAuthenticationConverter converter, SecurityContextRepository contextRepository) {
        this.cookieJwt = cookieJwt;
        this.jwtDecoder = jwtDecoder;
        this.converter = converter;
        this.contextRepository = contextRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = cookieJwt.leer(request);
        if (token != null && !token.isBlank() && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Jwt jwt = jwtDecoder.decode(token);
                Authentication auth = converter.convert(jwt);
                JwtAuthenticationToken autenticado = new JwtAuthenticationToken(jwt, auth.getAuthorities(), jwt.getSubject());
                autenticado.setAuthenticated(true);

                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(autenticado);
                SecurityContextHolder.setContext(context);
                contextRepository.saveContext(context, request, response);
            } catch (JwtException ex) {
                request.setAttribute(TOKEN_RECHAZADO, Boolean.TRUE);
                cookieJwt.borrar(response);
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }
}

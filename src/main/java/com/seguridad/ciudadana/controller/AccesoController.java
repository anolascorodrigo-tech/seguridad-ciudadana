package com.seguridad.ciudadana.controller;

import com.seguridad.ciudadana.security.CookieJwt;
import com.seguridad.ciudadana.security.TokenInspector;
import com.seguridad.ciudadana.usuario.Rol;
import com.seguridad.ciudadana.usuario.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccesoController {

    private final boolean demo;
    private final UsuarioService usuarioService;
    private final TokenInspector inspector;
    private final CookieJwt cookieJwt;

    public AccesoController(
            @Value("${seguridad.demo:true}") boolean demo,
            UsuarioService usuarioService,
            TokenInspector inspector,
            CookieJwt cookieJwt) {
        this.demo = demo;
        this.usuarioService = usuarioService;
        this.inspector = inspector;
        this.cookieJwt = cookieJwt;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/incidencias";
    }

    @GetMapping("/login")
    public String login(@CurrentSecurityContext(expression = "authentication") Authentication actual, Model model) {
        if (actual instanceof JwtAuthenticationToken) {
            return "redirect:/incidencias";
        }
        model.addAttribute("demo", demo);
        return "login";
    }

    @GetMapping("/admin/usuarios")
    public String usuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("roles", Rol.values());
        return "admin/usuarios";
    }

    @GetMapping("/token")
    public String token(@AuthenticationPrincipal Jwt jwt, HttpServletRequest request, Model model) {
        String raw = jwt != null ? jwt.getTokenValue() : cookieJwt.leer(request);
        model.addAttribute("jwt", jwt);
        model.addAttribute("inspeccion", inspector.inspeccionar(raw));
        return "token";
    }
}

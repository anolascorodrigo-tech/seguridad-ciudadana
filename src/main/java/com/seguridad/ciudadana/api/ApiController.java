package com.seguridad.ciudadana.api;

import com.seguridad.ciudadana.model.Incidencia;
import com.seguridad.ciudadana.security.JwtService;
import com.seguridad.ciudadana.security.TokenEmitido;
import com.seguridad.ciudadana.service.IncidenciaService;
import com.seguridad.ciudadana.usuario.UsuarioService;
import com.seguridad.ciudadana.usuario.UsuarioVista;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final AuthenticationManager autenticador;
    private final JwtService jwtService;
    private final IncidenciaService incidenciaService;
    private final UsuarioService usuarioService;

    public ApiController(AuthenticationManager autenticador, JwtService jwtService,
            IncidenciaService incidenciaService, UsuarioService usuarioService) {
        this.autenticador = autenticador;
        this.jwtService = jwtService;
        this.incidenciaService = incidenciaService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/auth/login")
    public TokenEmitido login(@Valid @RequestBody Credenciales credenciales) {
        return jwtService.emitir(autenticador.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        credenciales.username(), credenciales.password())));
    }

    @GetMapping("/me")
    public Map<String, Object> yo(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "username", jwt.getSubject(),
                "rol", jwt.getClaimAsString("rol"),
                "roles", jwt.getClaimAsStringList("roles"),
                "expiraEn", jwt.getExpiresAt());
    }

    @GetMapping("/incidencias")
    public List<Incidencia> listarIncidencias() {
        return incidenciaService.listarTodas();
    }

    @PostMapping("/incidencias")
    @ResponseStatus(HttpStatus.CREATED)
    public Incidencia crearIncidencia(@Valid @RequestBody Incidencia incidencia) {
        incidencia.setId(null);
        return incidenciaService.guardar(incidencia);
    }

    @DeleteMapping("/incidencias/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarIncidencia(@PathVariable Long id) {
        incidenciaService.eliminar(id);
    }

    @GetMapping("/admin/usuarios")
    public List<UsuarioVista> listarUsuarios() {
        return usuarioService.listar();
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail credencialesInvalidas() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Usuario o contrasena incorrectos");
    }
}

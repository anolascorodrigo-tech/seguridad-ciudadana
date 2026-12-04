package com.seguridad.ciudadana.config;

import com.seguridad.ciudadana.model.Incidencia;
import com.seguridad.ciudadana.repository.IncidenciaRepository;
import com.seguridad.ciudadana.usuario.Rol;
import com.seguridad.ciudadana.usuario.Usuario;
import com.seguridad.ciudadana.usuario.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(name = "seguridad.demo", havingValue = "true")
public class DatosDemo implements ApplicationRunner {

    private final UsuarioRepository usuarios;
    private final IncidenciaRepository incidencias;
    private final PasswordEncoder encoder;

    public DatosDemo(UsuarioRepository usuarios, IncidenciaRepository incidencias, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.incidencias = incidencias;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        crearUsuarioSiNoExiste("admin", "Admin123!", "Ada Administradora", Rol.ADMIN);
        crearUsuarioSiNoExiste("operador", "Operador123!", "Oscar Operador", Rol.OPERADOR);
        crearUsuarioSiNoExiste("user", "User123!", "Ursula Ciudadana", Rol.USER);

        if (incidencias.count() == 0) {
            LocalDateTime base = LocalDateTime.now();
            incidencias.saveAll(List.of(
                    new Incidencia("Robo al paso en esquina", "Robo", "Av. Pardo cdra. 4",
                            "Sustraccion de celular a transeunte cerca al parque.", base.minusMinutes(40)),
                    new Incidencia("Luminaria publica apagada", "Alumbrado", "Jr. Bolognesi cdra. 2",
                            "Poste sin luz desde hace dos noches en zona residencial.", base.minusMinutes(30)),
                    new Incidencia("Accidente de transito leve", "Accidente", "Av. Jose Galvez cdra. 8",
                            "Choque entre mototaxi y auto particular, se requiere patrullaje.", base.minusMinutes(20)),
                    new Incidencia("Ruidos molestos en local", "Convivencia", "Urb. El Trapecio Mz. B",
                            "Musica a alto volumen fuera del horario permitido.", base.minusMinutes(10)),
                    new Incidencia("Asalto a comercio local", "Asalto", "Av. Enrique Meiggs cdra. 5",
                            "Dos sujetos ingresaron a bodega; serenazgo acudio al punto.", base.minusMinutes(5))
            ));
        }
    }

    private void crearUsuarioSiNoExiste(String username, String rawPassword, String nombre, Rol rol) {
        if (usuarios.findByUsername(username).isEmpty()) {
            usuarios.save(new Usuario(username, encoder.encode(rawPassword), nombre, rol, true));
        }
    }
}

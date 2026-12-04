package com.seguridad.ciudadana.usuario;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarios;

    public UsuarioService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public List<UsuarioVista> listar() {
        return usuarios.findAll(Sort.by("username")).stream()
                .map(UsuarioVista::de)
                .toList();
    }
}

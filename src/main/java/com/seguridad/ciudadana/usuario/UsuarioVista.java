package com.seguridad.ciudadana.usuario;

public record UsuarioVista(String username, String nombre, Rol rol, boolean activo) {
    public static UsuarioVista de(Usuario u) {
        return new UsuarioVista(u.getUsername(), u.getNombre(), u.getRol(), u.isActivo());
    }
}

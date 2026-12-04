package com.seguridad.ciudadana.usuario;

public enum Rol {
    ADMIN("Administrador", "Acceso total, gestion de usuarios y consulta en pgAdmin"),
    OPERADOR("Operador", "Consulta, registro y eliminacion de incidencias"),
    USER("Ciudadano", "Consulta y reporte de incidencias (robos, accidentes, emergencias)");

    private final String etiqueta;
    private final String permisos;

    Rol(String etiqueta, String permisos) {
        this.etiqueta = etiqueta;
        this.permisos = permisos;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getPermisos() {
        return permisos;
    }
}

package com.seguridad.ciudadana.security;

public record TokenInspeccionado(
        String cabecera,
        String contenido,
        String parteCabecera,
        String parteContenido,
        String firma,
        String cambioFalso,
        boolean falsificacionRechazada,
        String motivoRechazo) {
}

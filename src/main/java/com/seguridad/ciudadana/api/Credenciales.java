package com.seguridad.ciudadana.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record Credenciales(
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Size(max = 72) String password) {
}

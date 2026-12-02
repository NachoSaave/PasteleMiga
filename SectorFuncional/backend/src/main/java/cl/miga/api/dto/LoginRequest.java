package cl.miga.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "El correo es requerido") @Size(max = 100) String correo,
        @NotBlank(message = "La contraseña es requerida") @Size(min = 4, max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres") String password) {}

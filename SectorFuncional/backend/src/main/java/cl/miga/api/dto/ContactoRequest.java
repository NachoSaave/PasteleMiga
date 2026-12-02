package cl.miga.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactoRequest(
        @NotBlank(message = "El nombre es requerido") @Size(max = 100) String nombre,
        @Size(max = 100) String correo,
        @NotBlank(message = "El comentario es requerido") @Size(max = 500, message = "Máximo 500 caracteres") String comentario) {}

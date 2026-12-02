package cl.miga.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank(message = "El nombre es requerido") @Size(max = 60) String nombre,
        @Size(max = 255) String descripcion) {}

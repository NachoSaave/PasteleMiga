package cl.miga.api.dto;

import cl.miga.api.model.Rol;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/** Usado tanto en el registro público como en el mantenedor del administrador. */
public record UsuarioRequest(
        @NotBlank(message = "El RUN es requerido") @Size(min = 7, max = 9, message = "El RUN debe tener entre 7 y 9 caracteres") String run,
        @NotBlank(message = "El nombre es requerido") @Size(max = 50) String nombre,
        @NotBlank(message = "Los apellidos son requeridos") @Size(max = 100) String apellidos,
        @NotBlank(message = "El correo es requerido") @Size(max = 100) String correo,
        /** Requerida al crear; opcional al editar (si viene vacía se mantiene la anterior). */
        @Size(max = 10, message = "La contraseña debe tener entre 4 y 10 caracteres") String password,
        @Past(message = "La fecha de nacimiento debe ser pasada") LocalDate fechaNacimiento,
        Rol rol,
        @Size(max = 80) String region,
        @Size(max = 80) String comuna,
        @NotBlank(message = "La dirección es requerida") @Size(max = 300) String direccion) {}

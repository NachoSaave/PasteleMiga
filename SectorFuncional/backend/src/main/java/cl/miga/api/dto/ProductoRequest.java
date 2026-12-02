package cl.miga.api.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank(message = "El código es requerido") @Size(min = 3, message = "El código debe tener al menos 3 caracteres") String codigo,
        @NotBlank(message = "El nombre es requerido") @Size(max = 100) String nombre,
        @Size(max = 150) String resumen,
        @Size(max = 500) String descripcion,
        @NotNull(message = "El precio es requerido") @DecimalMin(value = "0.0", message = "El precio no puede ser negativo") BigDecimal precio,
        @DecimalMin(value = "0.0") BigDecimal precioOferta,
        @NotNull(message = "El stock es requerido") @Min(value = 0, message = "El stock no puede ser negativo") Integer stock,
        @Min(value = 0, message = "El stock crítico no puede ser negativo") Integer stockCritico,
        @NotNull(message = "La categoría es requerida") Long categoriaId,
        String imagen,
        @Size(max = 40) String etiqueta,
        boolean personalizable,
        boolean sinGluten) {}

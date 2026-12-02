package cl.miga.api.dto;

import cl.miga.api.model.TipoEntrega;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record CheckoutRequest(
        @NotBlank(message = "El nombre es requerido") @Size(max = 150) String nombreCliente,
        @NotBlank(message = "El correo es requerido") @Size(max = 100) String correo,
        @Size(max = 20) String telefono,
        @NotNull(message = "Indica cómo quieres recibirlo") TipoEntrega tipoEntrega,
        @Size(max = 300) String direccion,
        @Size(max = 80) String region,
        @Size(max = 80) String comuna,
        LocalDate fechaEntrega,
        @Size(max = 40) String franjaEntrega,
        @Size(max = 500) String notas,
        String codigoDescuento,
        /** Pago simulado: una tarjeta que termina en 0000 es rechazada por la pasarela. */
        @NotBlank(message = "Los datos de pago son requeridos") String numeroTarjeta,
        @NotEmpty(message = "El carrito está vacío") @Valid List<Item> items) {

    public record Item(
            @NotNull Long productoId,
            @NotNull @Min(value = 1, message = "La cantidad mínima es 1") @Max(value = 50) Integer cantidad,
            @Min(8) @Max(16) Integer porciones,
            @Size(max = 60) String acabado,
            @Size(max = 30, message = "El mensaje admite máximo 30 caracteres") String mensaje) {}
}

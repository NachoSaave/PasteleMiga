package cl.miga.api.service;

import cl.miga.api.model.Producto;
import cl.miga.api.model.TipoEntrega;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Reglas de precio del negocio (también replicadas en el frontend para mostrar totales en vivo,
 * pero el backend siempre recalcula: el cliente nunca decide el precio).
 */
public final class PrecioCalculator {

    public static final BigDecimal ENVIO_GRATIS_DESDE = new BigDecimal("45.00");
    public static final BigDecimal COSTO_ENVIO = new BigDecimal("4.90");
    public static final BigDecimal PRECIO_MENSAJE = new BigDecimal("6.00");
    /** Recargo por tamaño sobre el precio base (8 porciones). */
    public static final Map<Integer, BigDecimal> RECARGO_PORCIONES = Map.of(
            8, BigDecimal.ZERO,
            12, new BigDecimal("10.00"),
            16, new BigDecimal("20.00"));
    /** Códigos de descuento vigentes y su porcentaje. */
    public static final Map<String, Integer> CODIGOS = Map.of("MIGA10", 10, "DULCE15", 15);

    private PrecioCalculator() {}

    public static BigDecimal precioUnitario(Producto p, Integer porciones, String mensaje) {
        BigDecimal precio = p.getPrecioFinal();
        if (p.isPersonalizable() && porciones != null) {
            BigDecimal recargo = RECARGO_PORCIONES.get(porciones);
            if (recargo == null) throw new IllegalArgumentException("Porciones no válidas: " + porciones);
            precio = precio.add(recargo);
            if (mensaje != null && !mensaje.isBlank()) precio = precio.add(PRECIO_MENSAJE);
        }
        return precio.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal envio(BigDecimal subtotal, TipoEntrega tipo) {
        if (tipo == TipoEntrega.RECOGIDA || subtotal.compareTo(ENVIO_GRATIS_DESDE) >= 0) return BigDecimal.ZERO.setScale(2);
        return COSTO_ENVIO;
    }

    public static BigDecimal descuento(BigDecimal subtotal, String codigo) {
        if (codigo == null || codigo.isBlank()) return BigDecimal.ZERO.setScale(2);
        Integer pct = CODIGOS.get(codigo.trim().toUpperCase());
        if (pct == null) return BigDecimal.ZERO.setScale(2);
        return subtotal.multiply(BigDecimal.valueOf(pct)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}

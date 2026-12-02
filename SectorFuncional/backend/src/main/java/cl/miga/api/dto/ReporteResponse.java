package cl.miga.api.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ReporteResponse(
        long totalProductos,
        long totalUsuarios,
        long totalClientes,
        long totalOrdenes,
        long ordenesRechazadas,
        BigDecimal ventasTotales,
        BigDecimal ticketPromedio,
        long productosCriticos,
        long mensajesSinLeer,
        Map<String, Long> unidadesPorCategoria,
        List<TopProducto> topProductos,
        Map<String, BigDecimal> ventasPorDia) {

    public record TopProducto(Long id, String nombre, long unidades, BigDecimal ingresos) {}
}

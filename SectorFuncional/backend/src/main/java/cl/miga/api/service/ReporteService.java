package cl.miga.api.service;

import cl.miga.api.dto.ReporteResponse;
import cl.miga.api.model.*;
import cl.miga.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final ProductoRepository productoRepo;
    private final UsuarioRepository usuarioRepo;
    private final BoletaRepository boletaRepo;
    private final MensajeContactoRepository mensajeRepo;

    public ReporteResponse resumen() {
        List<Boleta> todas = boletaRepo.findAll();
        List<Boleta> validas = todas.stream().filter(b -> b.getEstado() != EstadoBoleta.RECHAZADA).toList();

        BigDecimal ventas = validas.stream().map(Boleta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal ticket = validas.isEmpty() ? BigDecimal.ZERO
                : ventas.divide(BigDecimal.valueOf(validas.size()), 2, RoundingMode.HALF_UP);

        Map<String, Long> porCategoria = new TreeMap<>();
        Map<Long, ReporteResponse.TopProducto> top = new HashMap<>();
        for (Boleta b : validas) {
            for (DetalleBoleta d : b.getDetalles()) {
                Producto p = d.getProducto();
                porCategoria.merge(p.getCategoria().getNombre(), (long) d.getCantidad(), Long::sum);
                top.merge(p.getId(), new ReporteResponse.TopProducto(p.getId(), p.getNombre(), d.getCantidad(), d.getSubtotal()),
                        (a, n) -> new ReporteResponse.TopProducto(a.id(), a.nombre(), a.unidades() + n.unidades(), a.ingresos().add(n.ingresos())));
            }
        }

        // Ventas de los últimos 7 días (incluye días sin ventas)
        Map<String, BigDecimal> porDia = new LinkedHashMap<>();
        LocalDate hoy = LocalDate.now();
        for (int i = 6; i >= 0; i--) porDia.put(hoy.minusDays(i).toString(), BigDecimal.ZERO);
        for (Boleta b : validas) {
            String dia = b.getFecha().toLocalDate().toString();
            if (porDia.containsKey(dia)) porDia.merge(dia, b.getTotal(), BigDecimal::add);
        }

        return new ReporteResponse(
                productoRepo.count(),
                usuarioRepo.count(),
                usuarioRepo.countByRol(Rol.CLIENTE),
                validas.size(),
                todas.size() - validas.size(),
                ventas, ticket,
                productoRepo.findCriticos().size(),
                mensajeRepo.findAll().stream().filter(m -> !m.isLeido()).count(),
                porCategoria,
                top.values().stream().sorted(Comparator.comparingLong(ReporteResponse.TopProducto::unidades).reversed())
                        .limit(5).collect(Collectors.toList()),
                porDia);
    }
}

package cl.miga.api.service;

import cl.miga.api.dto.CheckoutRequest;
import cl.miga.api.exception.RecursoNoEncontradoException;
import cl.miga.api.exception.ReglaNegocioException;
import cl.miga.api.model.*;
import cl.miga.api.repository.BoletaRepository;
import cl.miga.api.repository.ProductoRepository;
import cl.miga.api.repository.UsuarioRepository;
import cl.miga.api.util.CorreoValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BoletaService {

    private final BoletaRepository boletaRepo;
    private final ProductoRepository productoRepo;
    private final UsuarioRepository usuarioRepo;

    public List<Boleta> listar() { return boletaRepo.findAllByOrderByFechaDesc(); }

    public List<Boleta> deUsuario(Long usuarioId) { return boletaRepo.findByUsuarioIdOrderByFechaDesc(usuarioId); }

    public Boleta obtener(Long id) {
        return boletaRepo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Boleta " + id + " no existe"));
    }

    /**
     * Procesa la compra: valida datos y stock, recalcula precios en el servidor, simula el pago
     * y descuenta stock solo si el pago es aprobado.
     */
    @Transactional
    public Boleta checkout(CheckoutRequest req, String correoAutenticado) {
        if (!CorreoValidator.esValido(req.correo()))
            throw new ReglaNegocioException("Solo se aceptan correos @duoc.cl, @profesor.duoc.cl y @gmail.com");
        if (req.tipoEntrega() == TipoEntrega.DOMICILIO && (req.direccion() == null || req.direccion().isBlank()))
            throw new ReglaNegocioException("La dirección es requerida para el envío a domicilio");

        Boleta boleta = Boleta.builder()
                .usuario(correoAutenticado == null ? null : usuarioRepo.findByCorreoIgnoreCase(correoAutenticado).orElse(null))
                .nombreCliente(req.nombreCliente().trim())
                .correo(req.correo().trim().toLowerCase())
                .telefono(req.telefono())
                .tipoEntrega(req.tipoEntrega())
                .direccion(req.tipoEntrega() == TipoEntrega.DOMICILIO ? req.direccion() : null)
                .region(req.region()).comuna(req.comuna())
                .fechaEntrega(req.fechaEntrega())
                .franjaEntrega(req.franjaEntrega())
                .notas(req.notas())
                .build();

        BigDecimal subtotal = BigDecimal.ZERO;
        boolean llevaTartaPersonalizada = false;
        for (CheckoutRequest.Item item : req.items()) {
            Producto p = productoRepo.findById(item.productoId())
                    .orElseThrow(() -> new ReglaNegocioException("Un producto del carrito ya no existe"));
            if (p.getStock() < item.cantidad())
                throw new ReglaNegocioException("No hay stock suficiente de \"" + p.getNombre() + "\" (quedan " + p.getStock() + ")");
            Integer porciones = p.isPersonalizable() ? item.porciones() : null;
            if (porciones != null) llevaTartaPersonalizada = true;
            BigDecimal unit;
            try {
                unit = PrecioCalculator.precioUnitario(p, porciones, item.mensaje());
            } catch (IllegalArgumentException e) {
                throw new ReglaNegocioException("Elige 8, 12 o 16 porciones");
            }
            BigDecimal linea = unit.multiply(BigDecimal.valueOf(item.cantidad()));
            subtotal = subtotal.add(linea);
            boleta.getDetalles().add(DetalleBoleta.builder()
                    .boleta(boleta).producto(p).cantidad(item.cantidad())
                    .precioUnitario(unit).subtotal(linea)
                    .porciones(porciones)
                    .acabado(porciones != null ? item.acabado() : null)
                    .mensaje(porciones != null ? item.mensaje() : null)
                    .build());
        }

        validarFechaEntrega(req.fechaEntrega(), llevaTartaPersonalizada);

        BigDecimal descuento = PrecioCalculator.descuento(subtotal, req.codigoDescuento());
        BigDecimal envio = PrecioCalculator.envio(subtotal, req.tipoEntrega());
        boleta.setSubtotal(subtotal);
        boleta.setDescuento(descuento);
        boleta.setEnvio(envio);
        boleta.setTotal(subtotal.subtract(descuento).add(envio));

        // Pasarela de pago simulada
        String tarjeta = req.numeroTarjeta().replaceAll("\\s", "");
        if (!tarjeta.matches("\\d{12,19}") || tarjeta.endsWith("0000")) {
            boleta.setEstado(EstadoBoleta.RECHAZADA);
            boleta.setMotivoRechazo("El banco no autorizó el pago. Revisa los datos de tu tarjeta o prueba con otra.");
            return boletaRepo.save(boleta);
        }

        boleta.setEstado(EstadoBoleta.PAGADA);
        boleta.getDetalles().forEach(d -> d.getProducto().setStock(d.getProducto().getStock() - d.getCantidad()));
        return boletaRepo.save(boleta);
    }

    @Transactional
    public Boleta cambiarEstado(Long id, EstadoBoleta estado) {
        Boleta b = obtener(id);
        if (b.getEstado() == EstadoBoleta.RECHAZADA)
            throw new ReglaNegocioException("Una boleta rechazada no puede cambiar de estado");
        if (estado == EstadoBoleta.RECHAZADA)
            throw new ReglaNegocioException("Estado no permitido");
        b.setEstado(estado);
        return boletaRepo.save(b);
    }

    static void validarFechaEntrega(LocalDate fecha, boolean llevaTartaPersonalizada) {
        if (fecha == null) throw new ReglaNegocioException("Indica la fecha de entrega");
        LocalDate minima = LocalDate.now().plusDays(llevaTartaPersonalizada ? 3 : 1);
        if (fecha.isBefore(minima))
            throw new ReglaNegocioException(llevaTartaPersonalizada
                    ? "Las tartas personalizadas necesitan al menos 72 h de antelación"
                    : "La entrega más próxima es mañana");
    }
}

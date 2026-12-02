package cl.miga.api;

import cl.miga.api.model.Producto;
import cl.miga.api.model.TipoEntrega;
import cl.miga.api.service.PrecioCalculator;
import cl.miga.api.util.CorreoValidator;
import cl.miga.api.util.RunValidator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ReglasNegocioTest {

    @Test
    void runValidoEInvalido() {
        assertTrue(RunValidator.esValido("123456785"));
        assertTrue(RunValidator.esValido("12.345.678-5"));
        assertFalse(RunValidator.esValido("123456789"));
        assertFalse(RunValidator.esValido("abc"));
    }

    @Test
    void correoSoloDominiosPermitidos() {
        assertTrue(CorreoValidator.esValido("lucia@gmail.com"));
        assertTrue(CorreoValidator.esValido("profe@profesor.duoc.cl"));
        assertFalse(CorreoValidator.esValido("lucia@hotmail.com"));
        assertFalse(CorreoValidator.esValido("sin-arroba"));
    }

    @Test
    void precioTartaPersonalizada() {
        Producto tarta = Producto.builder().precio(new BigDecimal("32.00")).personalizable(true).build();
        assertEquals(new BigDecimal("32.00"), PrecioCalculator.precioUnitario(tarta, 8, null));
        assertEquals(new BigDecimal("42.00"), PrecioCalculator.precioUnitario(tarta, 12, ""));
        assertEquals(new BigDecimal("58.00"), PrecioCalculator.precioUnitario(tarta, 16, "Feliz cumple"));
        assertThrows(IllegalArgumentException.class, () -> PrecioCalculator.precioUnitario(tarta, 10, null));
    }

    @Test
    void precioOfertaSeAplica() {
        Producto p = Producto.builder().precio(new BigDecimal("2.80")).precioOferta(new BigDecimal("2.20")).build();
        assertEquals(new BigDecimal("2.20"), PrecioCalculator.precioUnitario(p, null, null));
    }

    @Test
    void envioGratisDesde45() {
        assertEquals(0, PrecioCalculator.envio(new BigDecimal("45.00"), TipoEntrega.DOMICILIO).signum());
        assertEquals(new BigDecimal("4.90"), PrecioCalculator.envio(new BigDecimal("20.00"), TipoEntrega.DOMICILIO));
        assertEquals(0, PrecioCalculator.envio(new BigDecimal("5.00"), TipoEntrega.RECOGIDA).signum());
    }

    @Test
    void codigoDescuento() {
        assertEquals(new BigDecimal("4.50"), PrecioCalculator.descuento(new BigDecimal("45.00"), "miga10"));
        assertEquals(0, PrecioCalculator.descuento(new BigDecimal("45.00"), "NOEXISTE").signum());
    }
}

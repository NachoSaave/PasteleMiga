package cl.miga.api.config;

import cl.miga.api.model.*;
import cl.miga.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Carga datos iniciales solo si la base está vacía.
 * Usuarios de prueba:
 *   admin@duoc.cl / admin123     (ADMIN)
 *   vendedor@duoc.cl / vende123  (VENDEDOR)
 *   lucia@gmail.com / lucia123   (CLIENTE)
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoriaRepository categoriaRepo;
    private final ProductoRepository productoRepo;
    private final UsuarioRepository usuarioRepo;
    private final BoletaRepository boletaRepo;
    private final MensajeContactoRepository mensajeRepo;
    private final PasswordEncoder encoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (categoriaRepo.count() > 0) return;

        Categoria tartas = categoriaRepo.save(Categoria.builder().nombre("Tartas").descripcion("Para celebrar a lo grande").build());
        Categoria cookies = categoriaRepo.save(Categoria.builder().nombre("Cookies").descripcion("Crujientes por fuera, tiernas por dentro").build());
        Categoria bolleria = categoriaRepo.save(Categoria.builder().nombre("Bollería").descripcion("Masas hojaldradas y del día").build());

        Producto fresas = productoRepo.save(Producto.builder()
                .codigo("TAR-FRE-001").nombre("Tarta de fresas y nata")
                .resumen("Nuestra forma de celebrar la primavera.")
                .descripcion("Bizcocho esponjoso de vainilla, nata montada a mano y fresas de temporada. La favorita de la casa para cumpleaños y sobremesas largas.")
                .precio(new BigDecimal("32.00")).stock(20).stockCritico(3)
                .imagen("/img/tarta-fresas.jpg").etiqueta("La más querida").personalizable(true)
                .categoria(tartas).build());

        Producto cookie = productoRepo.save(Producto.builder()
                .codigo("COO-CHO-001").nombre("Cookie de chocolate")
                .resumen("Crujiente por fuera. Tierna por dentro.")
                .descripcion("Masa con mantequilla tostada, trozos de chocolate negro al 70 % y una pizca de sal en escamas. Preparada el día de la entrega.")
                .precio(new BigDecimal("3.50")).stock(60).stockCritico(10)
                .imagen("/img/cookie-chocolate.jpg").etiqueta("Recién salida")
                .categoria(cookies).build());

        Producto croissant = productoRepo.save(Producto.builder()
                .codigo("BOL-CRO-001").nombre("Croissant de mantequilla")
                .resumen("Mil capas de felicidad, una a una.")
                .descripcion("Masa laminada durante tres días con mantequilla 100 %. Dorado, crujiente y con ese interior alveolado que se deshace.")
                .precio(new BigDecimal("2.80")).precioOferta(new BigDecimal("2.20")).stock(4).stockCritico(5)
                .imagen("/img/croissant.jpg").etiqueta("100 % mantequilla")
                .categoria(bolleria).build());

        Producto pistacho = productoRepo.save(Producto.builder()
                .codigo("TAR-PIS-001").nombre("Tarta de pistacho")
                .resumen("Suave, delicada y con mucho pistacho.")
                .descripcion("Capas de bizcocho de pistacho con crema de mascarpone y praliné casero. Terminada con pistacho picado.")
                .precio(new BigDecimal("36.00")).stock(12).stockCritico(2)
                .imagen("/img/tarta-pistacho.jpg").etiqueta("Nuevo capricho").personalizable(true)
                .categoria(tartas).build());

        Producto cerezas = productoRepo.save(Producto.builder()
                .codigo("TAR-CER-001").nombre("Tarta de cerezas")
                .resumen("Rosa, alegre y sin gluten.")
                .descripcion("Bizcocho de almendra sin gluten, crema de cereza y decoración a manga, como las de antes. Elaborada en una zona separada del obrador.")
                .precio(new BigDecimal("38.00")).stock(8).stockCritico(2)
                .imagen("/img/decorando.jpg").etiqueta("Sin gluten").sinGluten(true)
                .categoria(tartas).build());

        Producto victoria = productoRepo.save(Producto.builder()
                .codigo("TAR-VIC-001").nombre("Victoria de fresas")
                .resumen("Dos pisos de bizcocho y mucha nata.")
                .descripcion("La clásica Victoria sponge: dos bizcochos de mantequilla rellenos de nata y mermelada casera de fresa.")
                .precio(new BigDecimal("34.00")).precioOferta(new BigDecimal("29.00")).stock(10).stockCritico(2)
                .imagen("/img/hero.jpg").etiqueta("Oferta de la semana")
                .categoria(tartas).build());

        Usuario admin = usuarioRepo.save(Usuario.builder()
                .run("111111111").nombre("Ana").apellidos("Miga Torres").correo("admin@duoc.cl")
                .password(encoder.encode("admin123")).rol(Rol.ADMIN)
                .region("Región Metropolitana de Santiago").comuna("Providencia").direccion("Av. Providencia 1234")
                .build());
        usuarioRepo.save(Usuario.builder()
                .run("222222222").nombre("Bruno").apellidos("Harina Pérez").correo("vendedor@duoc.cl")
                .password(encoder.encode("vende123")).rol(Rol.VENDEDOR)
                .region("Región Metropolitana de Santiago").comuna("Ñuñoa").direccion("Irarrázaval 456")
                .build());
        Usuario lucia = usuarioRepo.save(Usuario.builder()
                .run("123456785").nombre("Lucía").apellidos("Martínez Soto").correo("lucia@gmail.com")
                .password(encoder.encode("lucia123")).rol(Rol.CLIENTE).fechaNacimiento(LocalDate.of(1995, 12, 12))
                .region("Región de Valparaíso").comuna("Viña del Mar").direccion("Calle Valparaíso 789")
                .build());

        // Algunas órdenes de ejemplo para que el dashboard tenga datos
        crearBoleta(lucia, 6, EstadoBoleta.ENTREGADA, List.<Object[]>of(new Object[]{fresas, 1}, new Object[]{cookie, 4}));
        crearBoleta(lucia, 3, EstadoBoleta.ENTREGADA, List.<Object[]>of(new Object[]{pistacho, 1}));
        crearBoleta(null, 1, EstadoBoleta.EN_PREPARACION, List.<Object[]>of(new Object[]{croissant, 6}, new Object[]{cookie, 2}));
        crearBoleta(lucia, 0, EstadoBoleta.PAGADA, List.<Object[]>of(new Object[]{cerezas, 1}, new Object[]{victoria, 1}));

        mensajeRepo.save(MensajeContacto.builder().nombre("Carmen Ruiz").correo("carmen@gmail.com")
                .comentario("¿Hacéis tartas veganas por encargo? Me encantaría una para el cumpleaños de mi hermana.").build());

        System.out.println(">> Datos iniciales de Miga cargados. Admin: " + admin.getCorreo() + " / admin123");
    }

    private void crearBoleta(Usuario u, int diasAtras, EstadoBoleta estado, List<Object[]> lineas) {
        Boleta b = Boleta.builder()
                .usuario(u)
                .fecha(LocalDateTime.now().minusDays(diasAtras))
                .nombreCliente(u != null ? u.getNombre() + " " + u.getApellidos() : "Pedro González")
                .correo(u != null ? u.getCorreo() : "pedro@gmail.com")
                .tipoEntrega(u != null ? TipoEntrega.DOMICILIO : TipoEntrega.RECOGIDA)
                .direccion(u != null ? u.getDireccion() : null)
                .region(u != null ? u.getRegion() : null)
                .comuna(u != null ? u.getComuna() : null)
                .fechaEntrega(LocalDate.now().minusDays(diasAtras).plusDays(3))
                .franjaEntrega("De 10:00 a 14:00")
                .estado(estado)
                .build();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Object[] l : lineas) {
            Producto p = (Producto) l[0];
            int cant = (Integer) l[1];
            BigDecimal unit = p.getPrecioFinal();
            BigDecimal linea = unit.multiply(BigDecimal.valueOf(cant));
            subtotal = subtotal.add(linea);
            b.getDetalles().add(DetalleBoleta.builder().boleta(b).producto(p).cantidad(cant)
                    .precioUnitario(unit).subtotal(linea)
                    .porciones(p.isPersonalizable() ? 8 : null).acabado(p.isPersonalizable() ? "Clásico" : null).build());
        }
        BigDecimal envio = b.getTipoEntrega() == TipoEntrega.RECOGIDA || subtotal.compareTo(new BigDecimal("45")) >= 0
                ? BigDecimal.ZERO : new BigDecimal("4.90");
        b.setSubtotal(subtotal);
        b.setDescuento(BigDecimal.ZERO);
        b.setEnvio(envio);
        b.setTotal(subtotal.add(envio));
        boletaRepo.save(b);
    }
}

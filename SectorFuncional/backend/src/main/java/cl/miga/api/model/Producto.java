package cl.miga.api.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    /** Frase corta que aparece bajo el nombre en las tarjetas. */
    @Column(length = 150)
    private String resumen;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    /** Si tiene valor, el producto está en oferta con este precio. */
    @Column(precision = 10, scale = 2)
    private BigDecimal precioOferta;

    @Column(nullable = false)
    private Integer stock;

    private Integer stockCritico;

    private String imagen;

    /** Etiqueta editorial de la tarjeta: "La más querida", "Recién salida"... */
    @Column(length = 40)
    private String etiqueta;

    /** true si la tarta se puede personalizar en "Crea tu pedido". */
    @Builder.Default
    private boolean personalizable = false;

    @Builder.Default
    private boolean sinGluten = false;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    public boolean isEnOferta() {
        return precioOferta != null && precioOferta.compareTo(precio) < 0;
    }

    public boolean isStockCriticoAlcanzado() {
        return stockCritico != null && stock <= stockCritico;
    }

    public BigDecimal getPrecioFinal() {
        return isEnOferta() ? precioOferta : precio;
    }
}

package cl.miga.api.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "mensaje_contacto")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MensajeContacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 100)
    private String correo;

    @Column(nullable = false, length = 500)
    private String comentario;

    @Builder.Default
    private boolean leido = false;

    @Builder.Default
    private LocalDateTime fecha = LocalDateTime.now();
}

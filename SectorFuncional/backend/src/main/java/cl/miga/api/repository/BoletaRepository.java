package cl.miga.api.repository;

import cl.miga.api.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    List<Boleta> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
    List<Boleta> findAllByOrderByFechaDesc();
    List<Boleta> findByEstadoNot(EstadoBoleta estado);
}

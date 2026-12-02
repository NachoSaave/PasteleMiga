package cl.miga.api.repository;

import cl.miga.api.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
    List<Producto> findByCategoriaId(Long categoriaId);
    List<Producto> findByPrecioOfertaIsNotNull();
    long countByCategoriaId(Long categoriaId);
    @Query("select p from Producto p where p.stockCritico is not null and p.stock <= p.stockCritico") List<Producto> findCriticos();
}

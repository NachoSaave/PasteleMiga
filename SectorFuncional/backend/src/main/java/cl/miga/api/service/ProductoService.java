package cl.miga.api.service;

import cl.miga.api.dto.ProductoRequest;
import cl.miga.api.exception.RecursoNoEncontradoException;
import cl.miga.api.exception.ReglaNegocioException;
import cl.miga.api.model.Producto;
import cl.miga.api.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository repo;
    private final CategoriaService categoriaService;

    public List<Producto> listar(Long categoriaId) {
        return categoriaId == null ? repo.findAll() : repo.findByCategoriaId(categoriaId);
    }

    public List<Producto> ofertas() {
        return repo.findByPrecioOfertaIsNotNull().stream().filter(Producto::isEnOferta).toList();
    }

    public List<Producto> criticos() { return repo.findCriticos(); }

    public Producto obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Producto " + id + " no existe"));
    }

    @Transactional
    public Producto crear(ProductoRequest req) {
        if (repo.existsByCodigo(req.codigo().trim())) throw new ReglaNegocioException("Ya existe un producto con ese código");
        Producto p = new Producto();
        aplicar(p, req);
        return repo.save(p);
    }

    @Transactional
    public Producto actualizar(Long id, ProductoRequest req) {
        Producto p = obtener(id);
        if (!p.getCodigo().equals(req.codigo().trim()) && repo.existsByCodigo(req.codigo().trim()))
            throw new ReglaNegocioException("Ya existe un producto con ese código");
        aplicar(p, req);
        return repo.save(p);
    }

    @Transactional
    public void eliminar(Long id) {
        obtener(id);
        try {
            repo.deleteById(id);
            repo.flush();
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new ReglaNegocioException("El producto tiene ventas registradas; deja su stock en 0 en lugar de eliminarlo");
        }
    }

    private void aplicar(Producto p, ProductoRequest req) {
        if (req.precioOferta() != null && req.precioOferta().compareTo(req.precio()) >= 0)
            throw new ReglaNegocioException("El precio de oferta debe ser menor al precio normal");
        p.setCodigo(req.codigo().trim());
        p.setNombre(req.nombre().trim());
        p.setResumen(req.resumen());
        p.setDescripcion(req.descripcion());
        p.setPrecio(req.precio());
        p.setPrecioOferta(req.precioOferta());
        p.setStock(req.stock());
        p.setStockCritico(req.stockCritico());
        p.setImagen(req.imagen());
        p.setEtiqueta(req.etiqueta());
        p.setPersonalizable(req.personalizable());
        p.setSinGluten(req.sinGluten());
        p.setCategoria(categoriaService.obtener(req.categoriaId()));
    }
}

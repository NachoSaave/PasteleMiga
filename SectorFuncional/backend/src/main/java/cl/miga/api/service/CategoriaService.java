package cl.miga.api.service;

import cl.miga.api.dto.CategoriaRequest;
import cl.miga.api.exception.RecursoNoEncontradoException;
import cl.miga.api.exception.ReglaNegocioException;
import cl.miga.api.model.Categoria;
import cl.miga.api.repository.CategoriaRepository;
import cl.miga.api.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository repo;
    private final ProductoRepository productoRepo;

    public List<Categoria> listar() { return repo.findAll(); }

    public Categoria obtener(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Categoría " + id + " no existe"));
    }

    @Transactional
    public Categoria crear(CategoriaRequest req) {
        if (repo.existsByNombreIgnoreCase(req.nombre().trim())) throw new ReglaNegocioException("La categoría ya existe");
        return repo.save(Categoria.builder().nombre(req.nombre().trim()).descripcion(req.descripcion()).build());
    }

    @Transactional
    public Categoria actualizar(Long id, CategoriaRequest req) {
        Categoria c = obtener(id);
        if (!c.getNombre().equalsIgnoreCase(req.nombre().trim()) && repo.existsByNombreIgnoreCase(req.nombre().trim()))
            throw new ReglaNegocioException("La categoría ya existe");
        c.setNombre(req.nombre().trim());
        c.setDescripcion(req.descripcion());
        return repo.save(c);
    }

    @Transactional
    public void eliminar(Long id) {
        obtener(id);
        if (productoRepo.countByCategoriaId(id) > 0)
            throw new ReglaNegocioException("No se puede eliminar: la categoría tiene productos asociados");
        repo.deleteById(id);
    }
}

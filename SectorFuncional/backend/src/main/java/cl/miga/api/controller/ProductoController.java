package cl.miga.api.controller;

import cl.miga.api.dto.ProductoRequest;
import cl.miga.api.model.Producto;
import cl.miga.api.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Catálogo público y mantenedor de productos")
public class ProductoController {

    private final ProductoService service;

    @GetMapping
    @Operation(summary = "Lista productos (opcionalmente por categoría)")
    public List<Producto> listar(@RequestParam(required = false) Long categoriaId) {
        return service.listar(categoriaId);
    }

    @GetMapping("/ofertas")
    @Operation(summary = "Productos en oferta")
    public List<Producto> ofertas() { return service.ofertas(); }

    @GetMapping("/criticos")
    @Operation(summary = "Productos con stock crítico (ADMIN, VENDEDOR)")
    public List<Producto> criticos() { return service.criticos(); }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de un producto")
    public Producto obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crea un producto (ADMIN)")
    public Producto crear(@Valid @RequestBody ProductoRequest req) { return service.crear(req); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualiza un producto (ADMIN)")
    public Producto actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Elimina un producto (ADMIN)")
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}

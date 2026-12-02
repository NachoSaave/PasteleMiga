package cl.miga.api.controller;

import cl.miga.api.dto.UsuarioRequest;
import cl.miga.api.dto.UsuarioResponse;
import cl.miga.api.model.Boleta;
import cl.miga.api.service.BoletaService;
import cl.miga.api.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Usuarios", description = "Mantenedor de usuarios (solo ADMIN)")
public class UsuarioController {

    private final UsuarioService service;
    private final BoletaService boletaService;

    @GetMapping
    public List<UsuarioResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable Long id) { return service.obtener(id); }

    @GetMapping("/{id}/compras")
    @Operation(summary = "Historial de compras de un usuario")
    public List<Boleta> compras(@PathVariable Long id) {
        service.obtener(id);
        return boletaService.deUsuario(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest req) { return service.crear(req, null); }

    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest req) {
        return service.actualizar(id, req, true);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Desactiva un usuario (borrado lógico)")
    public void eliminar(@PathVariable Long id, Authentication auth) { service.eliminar(id, auth.getName()); }

    @PatchMapping("/{id}/reactivar")
    public UsuarioResponse reactivar(@PathVariable Long id) { return service.reactivar(id); }
}

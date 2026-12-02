package cl.miga.api.controller;

import cl.miga.api.dto.CheckoutRequest;
import cl.miga.api.model.Boleta;
import cl.miga.api.model.EstadoBoleta;
import cl.miga.api.service.BoletaService;
import cl.miga.api.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
@Tag(name = "Boletas / Órdenes", description = "Checkout y gestión de órdenes")
public class BoletaController {

    private final BoletaService service;
    private final UsuarioService usuarioService;

    @PostMapping("/checkout")
    @Operation(summary = "Procesa la compra. Devuelve 201 si el pago fue aprobado o 402 si fue rechazado (con la boleta).",
            description = "Pago simulado: cualquier tarjeta de 12-19 dígitos se aprueba, salvo las que terminan en 0000.")
    public ResponseEntity<Boleta> checkout(@Valid @RequestBody CheckoutRequest req, Authentication auth) {
        String correo = (auth == null || auth instanceof AnonymousAuthenticationToken) ? null : auth.getName();
        Boleta b = service.checkout(req, correo);
        HttpStatus status = b.getEstado() == EstadoBoleta.RECHAZADA ? HttpStatus.PAYMENT_REQUIRED : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(b);
    }

    @GetMapping("/mias")
    @Operation(summary = "Compras del usuario autenticado")
    public List<Boleta> mias(Authentication auth) {
        return service.deUsuario(usuarioService.buscarPorCorreo(auth.getName()).getId());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
    @Operation(summary = "Lista todas las órdenes (ADMIN, VENDEDOR)")
    public List<Boleta> listar() { return service.listar(); }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una boleta (ADMIN/VENDEDOR, o el cliente dueño)")
    public Boleta obtener(@PathVariable Long id, Authentication auth) {
        Boleta b = service.obtener(id);
        boolean staff = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_VENDEDOR"));
        if (!staff && (b.getUsuario() == null || !b.getUsuario().getCorreo().equalsIgnoreCase(auth.getName())))
            throw new AccessDeniedException("No es tu boleta");
        return b;
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cambia el estado de una orden (ADMIN)")
    public Boleta cambiarEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.cambiarEstado(id, EstadoBoleta.valueOf(body.get("estado")));
    }
}

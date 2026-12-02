package cl.miga.api.controller;

import cl.miga.api.dto.*;
import cl.miga.api.service.AuthService;
import cl.miga.api.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Login, registro y perfil con JWT")
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión y devuelve un token JWT")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un nuevo cliente")
    public AuthResponse registro(@Valid @RequestBody UsuarioRequest req) {
        return authService.registro(req);
    }

    @GetMapping("/me")
    @Operation(summary = "Datos del usuario autenticado")
    public UsuarioResponse me(Authentication auth) {
        return UsuarioResponse.of(usuarioService.buscarPorCorreo(auth.getName()));
    }

    @PutMapping("/me")
    @Operation(summary = "Actualiza el perfil del usuario autenticado (no puede cambiar su rol)")
    public UsuarioResponse actualizarPerfil(Authentication auth, @Valid @RequestBody UsuarioRequest req) {
        Long id = usuarioService.buscarPorCorreo(auth.getName()).getId();
        return usuarioService.actualizar(id, req, false);
    }
}

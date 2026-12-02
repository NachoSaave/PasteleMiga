package cl.miga.api.service;

import cl.miga.api.dto.AuthResponse;
import cl.miga.api.dto.LoginRequest;
import cl.miga.api.dto.UsuarioRequest;
import cl.miga.api.dto.UsuarioResponse;
import cl.miga.api.model.Rol;
import cl.miga.api.model.Usuario;
import cl.miga.api.repository.UsuarioRepository;
import cl.miga.api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.correo().trim().toLowerCase(), req.password()));
        Usuario u = usuarioRepository.findByCorreoIgnoreCase(req.correo().trim()).orElseThrow();
        return new AuthResponse(jwtService.generarToken(u.getCorreo(), u.getRol().name(), u.getId()), UsuarioResponse.of(u));
    }

    /** Registro público: siempre crea un CLIENTE, ignore lo que venga en "rol". */
    public AuthResponse registro(UsuarioRequest req) {
        UsuarioResponse creado = usuarioService.crear(req, Rol.CLIENTE);
        return new AuthResponse(jwtService.generarToken(creado.correo(), creado.rol().name(), creado.id()), creado);
    }
}

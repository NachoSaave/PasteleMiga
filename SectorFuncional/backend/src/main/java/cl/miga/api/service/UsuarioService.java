package cl.miga.api.service;

import cl.miga.api.dto.UsuarioRequest;
import cl.miga.api.dto.UsuarioResponse;
import cl.miga.api.exception.RecursoNoEncontradoException;
import cl.miga.api.exception.ReglaNegocioException;
import cl.miga.api.model.Rol;
import cl.miga.api.model.Usuario;
import cl.miga.api.repository.UsuarioRepository;
import cl.miga.api.util.CorreoValidator;
import cl.miga.api.util.RunValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioResponse> listar() {
        return repo.findAll().stream().map(UsuarioResponse::of).toList();
    }

    public Usuario buscarEntidad(Long id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + id + " no existe"));
    }

    public Usuario buscarPorCorreo(String correo) {
        return repo.findByCorreoIgnoreCase(correo).orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.of(buscarEntidad(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest req, Rol rolForzado) {
        validarComunes(req);
        String run = RunValidator.normalizar(req.run());
        String correo = req.correo().trim().toLowerCase();
        if (repo.existsByRun(run)) throw new ReglaNegocioException("Ya existe un usuario con ese RUN");
        if (repo.existsByCorreoIgnoreCase(correo)) throw new ReglaNegocioException("Ese correo ya está registrado");
        validarPassword(req.password(), true);

        Usuario u = Usuario.builder()
                .run(run).nombre(req.nombre().trim()).apellidos(req.apellidos().trim()).correo(correo)
                .password(passwordEncoder.encode(req.password()))
                .fechaNacimiento(req.fechaNacimiento())
                .rol(rolForzado != null ? rolForzado : (req.rol() != null ? req.rol() : Rol.CLIENTE))
                .region(req.region()).comuna(req.comuna()).direccion(req.direccion().trim())
                .build();
        return UsuarioResponse.of(repo.save(u));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest req, boolean puedeCambiarRol) {
        validarComunes(req);
        Usuario u = buscarEntidad(id);
        String run = RunValidator.normalizar(req.run());
        String correo = req.correo().trim().toLowerCase();
        if (!u.getRun().equals(run) && repo.existsByRun(run)) throw new ReglaNegocioException("Ya existe un usuario con ese RUN");
        if (!u.getCorreo().equalsIgnoreCase(correo) && repo.existsByCorreoIgnoreCase(correo))
            throw new ReglaNegocioException("Ese correo ya está registrado");

        u.setRun(run);
        u.setNombre(req.nombre().trim());
        u.setApellidos(req.apellidos().trim());
        u.setCorreo(correo);
        u.setFechaNacimiento(req.fechaNacimiento());
        u.setRegion(req.region());
        u.setComuna(req.comuna());
        u.setDireccion(req.direccion().trim());
        if (puedeCambiarRol && req.rol() != null) u.setRol(req.rol());
        if (req.password() != null && !req.password().isBlank()) {
            validarPassword(req.password(), true);
            u.setPassword(passwordEncoder.encode(req.password()));
        }
        return UsuarioResponse.of(repo.save(u));
    }

    @Transactional
    public void eliminar(Long id, String correoSolicitante) {
        Usuario u = buscarEntidad(id);
        if (u.getCorreo().equalsIgnoreCase(correoSolicitante))
            throw new ReglaNegocioException("No puedes eliminar tu propia cuenta");
        if (u.getRol() == Rol.ADMIN && repo.countByRol(Rol.ADMIN) <= 1)
            throw new ReglaNegocioException("Debe existir al menos un administrador");
        // Desactivación lógica: conserva el historial de boletas.
        u.setActivo(false);
        repo.save(u);
    }

    @Transactional
    public UsuarioResponse reactivar(Long id) {
        Usuario u = buscarEntidad(id);
        u.setActivo(true);
        return UsuarioResponse.of(repo.save(u));
    }

    private void validarComunes(UsuarioRequest req) {
        if (!RunValidator.esValido(req.run())) throw new ReglaNegocioException("El RUN no es válido");
        if (!CorreoValidator.esValido(req.correo()))
            throw new ReglaNegocioException("Solo se aceptan correos @duoc.cl, @profesor.duoc.cl y @gmail.com");
    }

    private void validarPassword(String password, boolean requerida) {
        if (password == null || password.isBlank()) {
            if (requerida) throw new ReglaNegocioException("La contraseña es requerida");
            return;
        }
        if (password.length() < 4 || password.length() > 10)
            throw new ReglaNegocioException("La contraseña debe tener entre 4 y 10 caracteres");
    }
}

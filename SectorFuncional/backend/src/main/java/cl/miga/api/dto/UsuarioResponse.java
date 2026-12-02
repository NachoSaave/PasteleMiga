package cl.miga.api.dto;

import cl.miga.api.model.Rol;
import cl.miga.api.model.Usuario;

import java.time.LocalDate;

public record UsuarioResponse(Long id, String run, String nombre, String apellidos, String correo,
                              LocalDate fechaNacimiento, Rol rol, String region, String comuna,
                              String direccion, boolean activo) {
    public static UsuarioResponse of(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo(),
                u.getFechaNacimiento(), u.getRol(), u.getRegion(), u.getComuna(), u.getDireccion(), u.isActivo());
    }
}

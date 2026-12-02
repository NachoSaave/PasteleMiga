package cl.miga.api.util;

import java.util.List;

/** Solo se aceptan correos @duoc.cl, @profesor.duoc.cl y @gmail.com (requisito del cliente). */
public final class CorreoValidator {

    public static final List<String> DOMINIOS = List.of("@duoc.cl", "@profesor.duoc.cl", "@gmail.com");

    private CorreoValidator() {}

    public static boolean esValido(String correo) {
        if (correo == null) return false;
        String c = correo.trim().toLowerCase();
        if (c.length() > 100 || !c.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) return false;
        return DOMINIOS.stream().anyMatch(c::endsWith);
    }
}

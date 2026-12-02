package cl.miga.api.util;

/**
 * Valida un RUN chileno sin puntos ni guion (ej: 19011022K) con el algoritmo módulo 11.
 */
public final class RunValidator {

    private RunValidator() {}

    public static String normalizar(String run) {
        return run == null ? "" : run.replace(".", "").replace("-", "").trim().toUpperCase();
    }

    public static boolean esValido(String run) {
        String r = normalizar(run);
        if (!r.matches("^\\d{6,8}[0-9K]$")) return false;
        String cuerpo = r.substring(0, r.length() - 1);
        char dv = r.charAt(r.length() - 1);
        int suma = 0, multiplo = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplo;
            multiplo = multiplo == 7 ? 2 : multiplo + 1;
        }
        int resto = 11 - (suma % 11);
        char esperado = resto == 11 ? '0' : resto == 10 ? 'K' : Character.forDigit(resto, 10);
        return dv == esperado;
    }
}

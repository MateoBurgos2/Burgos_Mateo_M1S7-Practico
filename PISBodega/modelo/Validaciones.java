package modelo;

/**
 * Reglas de validación reutilizables. Es de paquete: solo el modelo la usa.
 * Autor: Mateo Burgos | Fecha: 2026-12-06
 */
final class Validaciones {
    private Validaciones() { }

    /** Exige texto no nulo ni en blanco y lo devuelve sin espacios sobrantes. */
    static String texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " es obligatorio");
        }
        return valor.strip();
    }

    /** Exige que el texto cumpla un patrón (expresión regular). */
    static String patron(String valor, String regex, String campo) {
        String limpio = texto(valor, campo);
        if (!limpio.matches(regex)) {
            throw new IllegalArgumentException(campo + " con formato inválido: " + limpio);
        }
        return limpio;
    }

    /** Exige un entero mayor que cero. */
    static int positivo(int valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException(campo + " debe ser mayor que cero");
        }
        return valor;
    }
}

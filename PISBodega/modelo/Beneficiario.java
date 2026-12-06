package modelo;

/**
 * Familia o persona que recibe muebles. La cédula nunca sale completa.
 * Autor: Mateo Burgos | Fecha: 2026-12-06
 */
public class Beneficiario {
    private final String cedula;
    private final String nombre;
    private int integrantes;

    /** Crea el beneficiario; exige consentimiento (LOPDP) y valida los datos. */
    public Beneficiario(String cedula, String nombre, int integrantes, boolean consentimiento) {
        if (!consentimiento) {
            throw new IllegalArgumentException("No se registra sin consentimiento");
        }
        this.cedula = Validaciones.patron(cedula, "\\d{10}", "Cédula");
        this.nombre = Validaciones.texto(nombre, "Nombre");
        this.integrantes = validarIntegrantes(integrantes);
    }

    public String getNombre() { return nombre; }

    public int getIntegrantes() { return integrantes; }

    /** Devuelve la cédula enmascarada; no existe getter de la cédula completa. */
    public String getCedulaEnmascarada() { return "******" + cedula.substring(6); }

    /** Acceso de paquete: solo el padrón del modelo puede cambiar el hogar. */
    void actualizarIntegrantes(int nuevos) {
        this.integrantes = validarIntegrantes(nuevos);
    }

    /** Compara con una cédula completa sin exponerla (acceso de paquete). */
    boolean coincideCedula(String otra) { return cedula.equals(otra); }

    private static int validarIntegrantes(int n) {
        if (n < 1 || n > 20) {
            throw new IllegalArgumentException("Integrantes del hogar: de 1 a 20");
        }
        return n;
    }

    @Override
    public String toString() {
        return "Beneficiario{" + nombre + ", cédula=" + getCedulaEnmascarada()
                + ", integrantes=" + integrantes + "}";
    }
}

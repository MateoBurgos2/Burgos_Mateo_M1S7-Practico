package modelo;

/**
 * Persona u organización que dona materiales a la carpintería.
 * Autor: Mateo Burgos | Fecha: 2026-12-06
 */
public class Donante {
    private final String identificacion;
    private String nombre;
    private String telefono;

    /** Crea un donante validando identificación, nombre y teléfono. */
    public Donante(String identificacion, String nombre, String telefono) {
        this.identificacion = Validaciones.patron(identificacion, "\\d{10}", "Identificación");
        setNombre(nombre);
        setTelefono(telefono);
    }

    /** Devuelve el nombre: se necesita para los reportes. */
    public String getNombre() { return nombre; }

    /** Devuelve el teléfono enmascarado (en la etapa 1 se devolvía completo). */
    public String getTelefonoEnmascarado() {
        return "*******" + telefono.substring(7);
    }

    /** Devuelve la identificación enmascarada; la completa no sale de la clase. */
    public String getIdentificacionEnmascarada() {
        return "******" + identificacion.substring(6);
    }

    /** Cambia el nombre solo si no está vacío. */
    public final void setNombre(String nombre) {
        this.nombre = Validaciones.texto(nombre, "Nombre del donante");
    }

    /** Cambia el teléfono solo si tiene diez dígitos y empieza con 09. */
    public final void setTelefono(String telefono) {
        this.telefono = Validaciones.patron(telefono, "09\\d{8}", "Teléfono");
    }

    /** Texto legible sin datos personales completos. */
    @Override
    public String toString() {
        return "Donante{nombre='" + nombre + "', id=" + getIdentificacionEnmascarada() + "}";
    }
}

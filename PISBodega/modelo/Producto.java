package modelo;

import java.time.LocalDate;

/**
 * Material o insumo de la carpintería identificado por código.
 * El stock lo protege una CuentaStock; ingresar y despachar son de paquete
 * para que solo Bodega los use y siempre quede un movimiento registrado.
 * Autor: Mateo Burgos | Fecha: 2026-12-06
 */
public class Producto {
    /** Cuenta cuántos productos se han creado (atributo de clase). */
    private static int totalCreados = 0;

    private final String codigo;
    private String nombre;
    private final CuentaStock stock;
    private final LocalDate fechaCaducidad; // null si no caduca
    private final Donante donante;          // null si lo financia la Fundación

    /** Constructor completo: valida todos los datos antes de crear el objeto. */
    public Producto(String codigo, String nombre, int cantidadInicial,
                    LocalDate fechaCaducidad, Donante donante) {
        this.codigo = Validaciones.patron(codigo, "P\\d{3}", "Código");
        setNombre(nombre);
        this.stock = new CuentaStock(cantidadInicial);
        this.fechaCaducidad = fechaCaducidad;
        this.donante = donante;
        totalCreados++;
    }

    /** Constructor corto: delega en el completo con valores por defecto. */
    public Producto(String codigo, String nombre) {
        this(codigo, nombre, 0, null, null);
    }

    public String getCodigo() { return codigo; }

    public String getNombre() { return nombre; }

    /** Devuelve la cantidad disponible (no existe setter de cantidad). */
    public int getCantidad() { return stock.getSaldo(); }

    public LocalDate getFechaCaducidad() { return fechaCaducidad; }

    public Donante getDonante() { return donante; }

    /** Cambia el nombre solo si no está vacío. */
    public final void setNombre(String nombre) {
        this.nombre = Validaciones.texto(nombre, "Nombre del producto");
    }

    /** Suma unidades (solo desde el paquete modelo). */
    void ingresar(int unidades) { stock.ingresar(unidades); }

    /** Resta unidades (solo desde el paquete modelo). */
    void despachar(int unidades) { stock.despachar(unidades); }

    /** Indica si el producto ya caducó en la fecha dada. */
    public boolean estaCaducado(LocalDate fecha) {
        return fechaCaducidad != null && fechaCaducidad.isBefore(fecha);
    }

    /** Indica si el producto caducó hoy según el reloj del sistema. */
    public boolean estaCaducado() {
        return estaCaducado(LocalDate.now());
    }

    /** Devuelve cuántos productos se han creado. */
    public static int getTotalCreados() { return totalCreados; }

    @Override
    public String toString() {
        return codigo + " | " + nombre + " | cantidad=" + getCantidad()
                + " | caduca=" + (fechaCaducidad == null ? "no aplica" : fechaCaducidad);
    }
}

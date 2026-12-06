package modelo;

import java.time.LocalDate;

/**
 * Registro inmutable de un ingreso o despacho: la clase es final, todos los
 * campos son private final, no hay setters y los tipos son inmutables.
 * Autor: Mateo Burgos | Fecha: 2026-12-06
 */
public final class Movimiento {
    private final TipoMovimiento tipo;
    private final String codigoProducto;
    private final int cantidad;
    private final int saldoResultante;
    private final LocalDate fecha;

    /** Crea el movimiento; los datos ya vienen validados desde Bodega. */
    Movimiento(TipoMovimiento tipo, String codigoProducto, int cantidad, int saldoResultante) {
        this.tipo = tipo;
        this.codigoProducto = codigoProducto;
        this.cantidad = cantidad;
        this.saldoResultante = saldoResultante;
        this.fecha = LocalDate.now();
    }

    public TipoMovimiento getTipo() { return tipo; }
    public String getCodigoProducto() { return codigoProducto; }
    public int getCantidad() { return cantidad; }
    public int getSaldoResultante() { return saldoResultante; }
    public LocalDate getFecha() { return fecha; }

    @Override
    public String toString() {
        return tipo + " " + codigoProducto + " x" + cantidad + " -> saldo " + saldoResultante;
    }
}

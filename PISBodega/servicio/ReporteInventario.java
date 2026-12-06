package servicio;

import modelo.Bodega;
import modelo.Producto;
import java.time.LocalDate;

/**
 * Servicio que arma reportes usando solo la interfaz pública del modelo.
 * Autor: Mateo Burgos | Fecha: 2026-12-06
 */
public class ReporteInventario {
    private ReporteInventario() { }

    /** Devuelve el inventario como texto multilínea. */
    public static String generar(Bodega bodega, LocalDate fecha) {
        StringBuilder sb = new StringBuilder("--- Inventario (" + bodega.getCantidadProductos()
                + "/" + bodega.getCapacidad() + ") ---");
        for (Producto p : bodega.getProductos()) {
            sb.append("\n").append(p);
            if (p.estaCaducado(fecha)) {
                sb.append("  [CADUCADO]");
            }
        }
        return sb.toString();
    }

    /** Cuenta los productos caducados en la fecha dada. */
    public static int contarCaducados(Bodega bodega, LocalDate fecha) {
        int total = 0;
        for (Producto p : bodega.getProductos()) {
            if (p.estaCaducado(fecha)) {
                total++;
            }
        }
        return total;
    }
}

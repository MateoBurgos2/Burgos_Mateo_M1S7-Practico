package modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;

/**
 * Bodega con capacidad fija de productos distintos. Registra un Movimiento
 * por cada ingreso o despacho.
 * Autor: Mateo Burgos | Fecha: 2026-12-06
 */
public class Bodega {
    private final int capacidad;
    private final Producto[] productos;
    private int cantidadProductos;
    private final List<Movimiento> movimientos = new ArrayList<>();

    /** Crea una bodega con la capacidad indicada (mayor que cero). */
    public Bodega(int capacidad) {
        this.capacidad = Validaciones.positivo(capacidad, "Capacidad");
        this.productos = new Producto[capacidad];
    }

    public int getCapacidad() { return capacidad; }

    public int getCantidadProductos() { return cantidadProductos; }

    /** Agrega un producto; si trae stock inicial, registra su ingreso. */
    public void agregarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto es obligatorio");
        }
        if (cantidadProductos == capacidad) {
            throw new IllegalStateException("Bodega llena (capacidad " + capacidad + ")");
        }
        if (buscar(producto.getCodigo()) != null) {
            throw new IllegalArgumentException("Código repetido: " + producto.getCodigo());
        }
        productos[cantidadProductos++] = producto;
        if (producto.getCantidad() > 0) {
            registrar(TipoMovimiento.INGRESO, producto, producto.getCantidad());
        }
    }

    /** Busca por código; devuelve null si no existe. */
    public Producto buscar(String codigo) {
        for (int i = 0; i < cantidadProductos; i++) {
            if (productos[i].getCodigo().equals(codigo)) {
                return productos[i];
            }
        }
        return null;
    }

    /** Ingresa unidades a un producto existente y registra el movimiento. */
    public void ingresar(String codigo, int unidades) {
        Producto p = existente(codigo);
        p.ingresar(unidades);                       // si falla, no se registra nada
        registrar(TipoMovimiento.INGRESO, p, unidades);
    }

    /** Despacha unidades de un producto existente y registra el movimiento. */
    public void despachar(String codigo, int unidades) {
        Producto p = existente(codigo);
        p.despachar(unidades);                      // si falla, no se registra nada
        registrar(TipoMovimiento.DESPACHO, p, unidades);
    }

    /** Devuelve una COPIA defensiva del arreglo (sin posiciones vacías). */
    public Producto[] getProductos() {
        return Arrays.copyOf(productos, cantidadProductos);
    }

    /**
     * SOLO PARA DEMOSTRAR LA FUGA DE REPRESENTACIÓN: devuelve el arreglo interno.
     * No usar en código real.
     */
    public Producto[] exponerArregloInterno() { return productos; }

    /** Devuelve los movimientos como lista no modificable (copia). */
    public List<Movimiento> getMovimientos() { return List.copyOf(movimientos); }

    private Producto existente(String codigo) {
        Producto p = buscar(codigo);
        if (p == null) {
            throw new IllegalArgumentException("No existe el producto " + codigo);
        }
        return p;
    }

    private void registrar(TipoMovimiento tipo, Producto p, int unidades) {
        movimientos.add(new Movimiento(tipo, p.getCodigo(), unidades, p.getCantidad()));
    }
}

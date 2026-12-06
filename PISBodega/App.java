import modelo.Beneficiario;
import modelo.Bodega;
import modelo.CuentaStock;
import modelo.Donante;
import modelo.Padron;
import modelo.Producto;
import servicio.ReporteInventario;

import java.time.LocalDate;
import java.util.function.Supplier;

/**
 * Programa principal de la etapa 2 (Sesión 10): integra clases, métodos,
 * encapsulamiento y modificadores de acceso, y ejecuta los casos de prueba.
 * Autor: Mateo Burgos | Fecha: 2026-12-06
 */
public class App {
    private static int aprobados = 0;
    private static int total = 0;

    public static void main(String[] args) {
        LocalDate hoy = LocalDate.now();
        System.out.println("Autor: Mateo Burgos | Fecha del sistema: " + hoy);

        // ---------- Escenario base (datos ficticios) ----------
        Donante donante = new Donante("1700000001", "Ferretería Donante Prueba", "0990000001");
        Bodega bodega = new Bodega(10);
        bodega.agregarProducto(new Producto("P001", "Tablero MDF", 50, null, donante));
        bodega.agregarProducto(new Producto("P002", "Clavos 2 pulgadas", 200, null, null));
        bodega.agregarProducto(new Producto("P003", "Pegamento para madera", 20, hoy.plusDays(90), donante));
        bodega.agregarProducto(new Producto("P004", "Barniz marino", 10, hoy.minusDays(10), donante));
        Producto lija = new Producto("P005", "Lija");
        bodega.agregarProducto(lija);
        bodega.ingresar("P005", 100);
        System.out.println(donante + " | tel " + donante.getTelefonoEnmascarado());
        System.out.println(ReporteInventario.generar(bodega, hoy));

        // ---------- 1. Invariantes de CuentaStock con try-catch simple ----------
        System.out.println("\n=== 1. INTENTOS DE VIOLAR LA INVARIANTE ===");
        try {
            bodega.despachar("P003", 500);
            System.out.println("ERROR: se permitió despachar de más");
        } catch (IllegalStateException e) {
            System.out.println("Capturado (despachar de más): " + e.getMessage());
        }
        try {
            bodega.ingresar("P003", -5);
            System.out.println("ERROR: se permitió ingresar negativos");
        } catch (IllegalArgumentException e) {
            System.out.println("Capturado (ingresar negativo): " + e.getMessage());
        }

        System.out.println("\n--- Casos de prueba: invariantes (CuentaStock) ---");
        rechazo("CP01", "despachar 500 de P003 (hay 20)", IllegalStateException.class,
                () -> bodega.despachar("P003", 500));
        rechazo("CP02", "ingresar -5 a P003", IllegalArgumentException.class,
                () -> bodega.ingresar("P003", -5));
        rechazo("CP03", "ingresar 0 a P003 (límite)", IllegalArgumentException.class,
                () -> bodega.ingresar("P003", 0));
        caso("CP04", "despachar 200 de P002 (todo el stock, límite)", "0", () -> {
            bodega.despachar("P002", 200);
            return bodega.buscar("P002").getCantidad();
        });
        caso("CP05", "CuentaStock(99999).ingresar(1) (llega al máximo, límite)", "100000", () -> {
            CuentaStock c = new CuentaStock(CuentaStock.MAXIMO - 1);
            c.ingresar(1);
            return c.getSaldo();
        });
        rechazo("CP06", "CuentaStock(100000).ingresar(1) (supera el máximo)", IllegalStateException.class,
                () -> new CuentaStock(CuentaStock.MAXIMO).ingresar(1));
        caso("CP07", "stock de P003 tras los intentos fallidos", "20",
                () -> bodega.buscar("P003").getCantidad());

        // ---------- 2. Movimiento inmutable ----------
        System.out.println("\n=== 2. MOVIMIENTOS REGISTRADOS ===");
        bodega.despachar("P001", 10);
        bodega.getMovimientos().forEach(m -> System.out.println("  " + m));
        System.out.println("\n--- Casos de prueba: movimientos ---");
        caso("CP08", "movimientos tras 5 ingresos y 2 despachos (los fallidos no cuentan)", "7",
                () -> bodega.getMovimientos().size());
        caso("CP09", "primer movimiento registrado", "INGRESO P001 x50 -> saldo 50",
                () -> bodega.getMovimientos().get(0));
        rechazo("CP10", "vaciar la lista que devuelve getMovimientos()", UnsupportedOperationException.class,
                () -> bodega.getMovimientos().clear());

        // ---------- 3. Beneficiario ----------
        System.out.println("\n=== 3. BENEFICIARIO Y ACCESO DE PAQUETE ===");
        Padron padron = new Padron();
        Beneficiario ben = new Beneficiario("1700000002", "Beneficiario Prueba", 4, true);
        padron.registrar("1700000002", ben);
        System.out.println(ben);
        System.out.println("\n--- Casos de prueba: beneficiario ---");
        caso("CP11", "cédula 1700000002 enmascarada", "******0002", ben::getCedulaEnmascarada);
        caso("CP12", "padrón: actualizar de 4 a 6 integrantes", "6", () -> {
            padron.actualizarIntegrantes("1700000002", 6);
            return ben.getIntegrantes();
        });
        caso("CP13", "padrón: actualizar a 20 integrantes (límite)", "20", () -> {
            padron.actualizarIntegrantes("1700000002", 20);
            return ben.getIntegrantes();
        });
        rechazo("CP14", "padrón: actualizar a 21 integrantes", IllegalArgumentException.class,
                () -> padron.actualizarIntegrantes("1700000002", 21));
        rechazo("CP15", "padrón: actualizar a 0 integrantes", IllegalArgumentException.class,
                () -> padron.actualizarIntegrantes("1700000002", 0));
        rechazo("CP16", "registrar beneficiario sin consentimiento", IllegalArgumentException.class,
                () -> new Beneficiario("1700000003", "Sin Permiso", 3, false));
        rechazo("CP17", "padrón: cédula inexistente", IllegalArgumentException.class,
                () -> padron.actualizarIntegrantes("1799999999", 3));

        // ---------- 4. Producto ----------
        System.out.println("\n--- Casos de prueba: producto ---");
        rechazo("CP18", "setNombre(\"   \") en P001", IllegalArgumentException.class,
                () -> bodega.buscar("P001").setNombre("   "));
        caso("CP19", "setNombre(\"  Tablero MDF 15 mm \") (se quitan espacios)", "Tablero MDF 15 mm", () -> {
            bodega.buscar("P001").setNombre("  Tablero MDF 15 mm ");
            return bodega.buscar("P001").getNombre();
        });
        rechazo("CP20", "new Producto(\"X1\", \"Cola\") (código inválido)", IllegalArgumentException.class,
                () -> new Producto("X1", "Cola"));
        int antes = Producto.getTotalCreados();
        caso("CP21", "contador static: 1 creación válida y 1 inválida", String.valueOf(antes + 1), () -> {
            new Producto("P900", "Cola blanca");
            try {
                new Producto("???", "Inválido");
            } catch (IllegalArgumentException e) {
                // no se cuenta: falló antes de terminar el constructor
            }
            return Producto.getTotalCreados();
        });
        caso("CP22", "ReporteInventario: productos caducados", "1",
                () -> ReporteInventario.contarCaducados(bodega, hoy));

        // ---------- 5. Fuga de representación ----------
        System.out.println("\n=== 4. FUGA DE REPRESENTACIÓN Y COPIA DEFENSIVA ===");
        Bodega demo = new Bodega(3);
        demo.agregarProducto(new Producto("P101", "Bisagra", 30, null, null));
        demo.agregarProducto(new Producto("P102", "Tornillo", 80, null, null));
        Producto[] interno = demo.exponerArregloInterno();
        interno[0] = null; // el código externo daña la bodega sin pasar por ninguna validación
        System.out.println("Tras alterar el arreglo interno, primer producto = " + demo.getProductos()[0]);
        try {
            demo.buscar("P102");
        } catch (NullPointerException e) {
            System.out.println("Capturado: la bodega quedó corrupta (NullPointerException al buscar)");
        }
        Bodega segura = new Bodega(3);
        segura.agregarProducto(new Producto("P201", "Bisagra", 30, null, null));
        segura.agregarProducto(new Producto("P202", "Tornillo", 80, null, null));
        Producto[] copia = segura.getProductos();
        copia[0] = null; // solo se altera la copia
        System.out.println("Tras alterar la copia, la bodega sigue con: " + segura.getProductos()[0]);
        System.out.println("\n--- Casos de prueba: fuga de representación ---");
        caso("CP23", "alterar el arreglo interno expuesto (fuga)", "true",
                () -> demo.getProductos()[0] == null);
        caso("CP24", "alterar la copia defensiva de getProductos()", "true",
                () -> segura.getProductos()[0] != null);

        System.out.println("\nResultado: " + aprobados + "/" + total + " casos aprobados");
    }

    /** Ejecuta una acción y compara el texto obtenido con el esperado. */
    private static void caso(String id, String entrada, String esperado, Supplier<Object> accion) {
        String obtenido;
        try {
            obtenido = String.valueOf(accion.get());
        } catch (RuntimeException e) {
            obtenido = e.getClass().getSimpleName() + ": " + e.getMessage();
        }
        registrar(id, entrada, esperado, obtenido, esperado.equals(obtenido));
    }

    /** Verifica que una acción lance el tipo de excepción esperado. */
    private static void rechazo(String id, String entrada,
                                Class<? extends RuntimeException> tipo, Runnable accion) {
        String obtenido;
        boolean ok;
        try {
            accion.run();
            obtenido = "sin excepción";
            ok = false;
        } catch (RuntimeException e) {
            String msg = e.getMessage() == null ? "(sin mensaje)" : e.getMessage();
            obtenido = e.getClass().getSimpleName() + ": " + msg;
            ok = tipo.isInstance(e);
        }
        registrar(id, entrada, tipo.getSimpleName(), obtenido, ok);
    }

    private static void registrar(String id, String entrada, String esperado,
                                  String obtenido, boolean ok) {
        total++;
        if (ok) {
            aprobados++;
        }
        System.out.println("[" + (ok ? "OK" : "FALLA") + "] " + id + " | " + entrada);
        System.out.println("      esperado: " + esperado + " | obtenido: " + obtenido);
    }
}

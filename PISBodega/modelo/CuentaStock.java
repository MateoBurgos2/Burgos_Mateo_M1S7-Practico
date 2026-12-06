package modelo;

/**
 * Cuenta de stock que protege su invariante: 0 <= saldo <= MAXIMO.
 * Autor: Mateo Burgos | Fecha: 2026-12-06
 */
public class CuentaStock {
    /** Tope de unidades por producto (supuesto del prototipo). */
    public static final int MAXIMO = 100_000;

    private int saldo;

    /** Crea la cuenta con un saldo inicial válido. */
    public CuentaStock(int saldoInicial) {
        if (saldoInicial < 0 || saldoInicial > MAXIMO) {
            throw new IllegalArgumentException("Saldo inicial fuera de rango: " + saldoInicial);
        }
        this.saldo = saldoInicial;
    }

    /** Devuelve el saldo actual. */
    public int getSaldo() { return saldo; }

    /** Suma unidades: deben ser positivas y no superar el máximo. */
    public void ingresar(int unidades) {
        Validaciones.positivo(unidades, "Unidades a ingresar");
        if (unidades > MAXIMO - saldo) {
            throw new IllegalStateException("Se superaría el máximo de " + MAXIMO + " unidades");
        }
        saldo += unidades;
    }

    /** Resta unidades: deben ser positivas y no superar el saldo. */
    public void despachar(int unidades) {
        Validaciones.positivo(unidades, "Unidades a despachar");
        if (unidades > saldo) {
            throw new IllegalStateException("Saldo insuficiente: hay " + saldo
                    + " y se piden " + unidades);
        }
        saldo -= unidades;
    }
}

package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Padrón de beneficiarios: puerta controlada para actualizar el hogar.
 * Autor: Mateo Burgos | Fecha: 2026-12-06
 */
public class Padron {
    private final List<Beneficiario> beneficiarios = new ArrayList<>();

    /** Registra un beneficiario sin repetir cédula. */
    public void registrar(String cedula, Beneficiario nuevo) {
        if (nuevo == null || buscar(cedula) != null) {
            throw new IllegalArgumentException("Beneficiario nulo o cédula repetida");
        }
        beneficiarios.add(nuevo);
    }

    /** Busca por cédula completa; devuelve null si no existe. */
    public Beneficiario buscar(String cedula) {
        for (Beneficiario b : beneficiarios) {
            if (b.coincideCedula(cedula)) {
                return b;
            }
        }
        return null;
    }

    /** Actualiza los integrantes (usa el método de paquete de Beneficiario). */
    public void actualizarIntegrantes(String cedula, int nuevos) {
        Beneficiario b = buscar(cedula);
        if (b == null) {
            throw new IllegalArgumentException("No existe un beneficiario con esa cédula");
        }
        b.actualizarIntegrantes(nuevos);
    }
}

package util;

import java.time.LocalDate;

/** Validaciones de datos de entrada. Lanzan IllegalArgumentException con un mensaje claro. */
public class Validador {

    private Validador() {
    }

    public static String textoNoVacio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " no puede estar vacío.");
        }
        return valor.trim();
    }

    public static String dni(String valor) {
        if (valor == null || !valor.trim().matches("\\d{8}")) {
            throw new IllegalArgumentException("El DNI debe tener exactamente 8 dígitos.");
        }
        return valor.trim();
    }

    /** El teléfono es opcional: devuelve null si viene vacío. */
    public static String telefonoOpcional(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }
        if (!valor.trim().matches("\\d{7,9}")) {
            throw new IllegalArgumentException("El teléfono debe tener entre 7 y 9 dígitos.");
        }
        return valor.trim();
    }

    public static double precio(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0.");
        }
        return valor;
    }

    public static int stock(int valor) {
        if (valor < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        return valor;
    }

    public static LocalDate fechaFutura(LocalDate valor) {
        if (valor == null || valor.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de vencimiento no puede estar en el pasado.");
        }
        return valor;
    }
}

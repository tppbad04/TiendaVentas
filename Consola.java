package vista;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Entrada y salida por consola con validación (repite la pregunta hasta recibir un dato válido). */
public class Consola {
    private static final Scanner SC = new Scanner(System.in);

    private Consola() {
    }

    public static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }

    public static void linea() {
        System.out.println("--------------------------------------------------------------");
    }

    public static String texto(String mensaje) {
        System.out.print(mensaje);
        try {
            return SC.nextLine().trim();
        } catch (NoSuchElementException e) {
            throw new IllegalStateException("Entrada cerrada.");
        }
    }

    public static int entero(String mensaje) {
        while (true) {
            String valor = texto(mensaje);
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un número entero válido.");
            }
        }
    }

    public static double decimal(String mensaje) {
        while (true) {
            String valor = texto(mensaje).replace(',', '.');
            try {
                return Double.parseDouble(valor);
            } catch (NumberFormatException e) {
                System.out.println("Ingresa un número válido (ejemplo: 12.50).");
            }
        }
    }

    public static LocalDate fecha(String mensaje) {
        while (true) {
            String valor = texto(mensaje + " (aaaa-mm-dd): ");
            try {
                return LocalDate.parse(valor);
            } catch (DateTimeParseException e) {
                System.out.println("Formato de fecha inválido. Ejemplo: 2026-12-31");
            }
        }
    }

    public static boolean confirmar(String mensaje) {
        while (true) {
            String valor = texto(mensaje + " (s/n): ").toLowerCase();
            if (valor.equals("s") || valor.equals("si") || valor.equals("sí")) {
                return true;
            }
            if (valor.equals("n") || valor.equals("no")) {
                return false;
            }
            System.out.println("Responde s o n.");
        }
    }

    public static void pausa() {
        texto("\nPresiona ENTER para continuar...");
    }
}

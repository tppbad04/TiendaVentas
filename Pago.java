package modelo;

/** Interfaz de medios de pago. Cada implementación aplica su propia lógica (polimorfismo). */
public interface Pago {
    boolean procesar(double monto);

    /** Nombre que se guarda en la columna metodo_pago. */
    String getNombre();

    /** Texto para la boleta. Las implementaciones pueden personalizarlo. */
    default String getResumen(double total) {
        return getNombre();
    }
}

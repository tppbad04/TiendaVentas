package modelo;

public class PagoTarjeta implements Pago {
    private final String ultimosDigitos;

    /** Solo se maneja los últimos 4 dígitos; nunca el número completo de la tarjeta. */
    public PagoTarjeta(String ultimosDigitos) {
        this.ultimosDigitos = ultimosDigitos;
    }

    @Override
    public boolean procesar(double monto) {
        // Simulación: se aprueba si se ingresaron 4 dígitos válidos.
        return ultimosDigitos != null && ultimosDigitos.matches("\\d{4}");
    }

    @Override
    public String getNombre() { return "TARJETA"; }

    @Override
    public String getResumen(double total) {
        return "TARJETA | **** " + ultimosDigitos;
    }
}

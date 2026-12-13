package modelo;

public class PagoYape implements Pago {
    private final String celular;
    private final String codigoAprobacion;

    public PagoYape(String celular, String codigoAprobacion) {
        this.celular = celular;
        this.codigoAprobacion = codigoAprobacion;
    }

    @Override
    public boolean procesar(double monto) {
        // Simulación: celular de 9 dígitos y código de aprobación de 6 dígitos.
        return celular != null && celular.matches("\\d{9}")
                && codigoAprobacion != null && codigoAprobacion.matches("\\d{6}");
    }

    @Override
    public String getNombre() { return "YAPE"; }

    @Override
    public String getResumen(double total) {
        return "YAPE | Cel. " + celular;
    }
}

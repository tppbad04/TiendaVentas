package modelo;

import java.util.Locale;

public class PagoEfectivo implements Pago {
    private final double montoEntregado;

    public PagoEfectivo(double montoEntregado) {
        this.montoEntregado = montoEntregado;
    }

    @Override
    public boolean procesar(double monto) {
        return montoEntregado >= monto;
    }

    @Override
    public String getNombre() { return "EFECTIVO"; }

    @Override
    public String getResumen(double total) {
        return String.format(Locale.US,
                "EFECTIVO | Entregado: S/ %.2f | Vuelto: S/ %.2f",
                montoEntregado, montoEntregado - total);
    }
}

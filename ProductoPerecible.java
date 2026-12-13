package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ProductoPerecible extends Producto {
    public static final int DIAS_PARA_DESCUENTO = 3;
    public static final double FACTOR_DESCUENTO = 0.80; // 20% de descuento

    private LocalDate fechaVencimiento;

    public ProductoPerecible(int id, String nombre, double precio, int stock,
                             LocalDate fechaVencimiento) {
        super(id, nombre, precio, stock);
        this.fechaVencimiento = fechaVencimiento;
    }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fecha) { this.fechaVencimiento = fecha; }

    public boolean estaPorVencer() {
        long dias = ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
        return dias <= DIAS_PARA_DESCUENTO;
    }

    @Override
    public double getPrecioFinal() {
        double precioFinal = estaPorVencer() ? getPrecio() * FACTOR_DESCUENTO : getPrecio();
        return Math.round(precioFinal * 100.0) / 100.0;
    }

    @Override
    public String getTipo() { return "PERECIBLE"; }
}

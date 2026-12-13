package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Venta con su carrito de detalles (composición: los detalles no existen sin la venta). */
public class Venta {
    public static final double IGV = 0.18;

    private int id;
    private final LocalDateTime fecha;
    private final Cliente cliente;
    private final Empleado empleado;
    private final List<DetalleVenta> detalles = new ArrayList<>();
    private Pago pago;
    private double total;

    public Venta(Cliente cliente, Empleado empleado) {
        this.cliente = cliente;
        this.empleado = empleado;
        this.fecha = LocalDateTime.now();
    }

    public void agregarDetalle(Producto producto, int cantidad) throws StockInsuficienteException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
        }
        for (DetalleVenta d : detalles) {
            if (d.getProducto().getId() == producto.getId()) {
                validarStock(producto, d.getCantidad() + cantidad);
                d.setCantidad(d.getCantidad() + cantidad);
                return;
            }
        }
        validarStock(producto, cantidad);
        detalles.add(new DetalleVenta(producto, cantidad));
    }

    public boolean quitarDetalle(int idProducto) {
        return detalles.removeIf(d -> d.getProducto().getId() == idProducto);
    }

    private void validarStock(Producto p, int cantidadTotal) throws StockInsuficienteException {
        if (cantidadTotal > p.getStock()) {
            throw new StockInsuficienteException(
                    "Stock insuficiente de " + p.getNombre() + ". Disponible: " + p.getStock());
        }
    }

    public double calcularTotal() {
        double suma = 0;
        for (DetalleVenta d : detalles) {
            suma += d.calcularSubtotal();
        }
        total = Math.round(suma * 100.0) / 100.0;
        return total;
    }

    /** Los precios ya incluyen IGV: se desglosa la base imponible y el impuesto. */
    public double getSubtotalSinIgv() { return total / (1 + IGV); }
    public double getIgv() { return total - getSubtotalSinIgv(); }

    public boolean estaVacia() { return detalles.isEmpty(); }

    public String generarBoleta() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("========== BOLETA DE VENTA Nro. ").append(id).append(" ==========\n");
        sb.append("Fecha: ").append(fecha.format(fmt)).append("\n");
        sb.append("Cliente: ").append(cliente.getNombre()).append("\n");
        sb.append("Atendido por: ").append(empleado.getNombre()).append("\n");
        sb.append("----------------------------------------------\n");
        for (DetalleVenta d : detalles) {
            String nombre = d.getProducto().getNombre();
            if (nombre.length() > 18) {
                nombre = nombre.substring(0, 18);
            }
            sb.append(String.format(Locale.US, "%d x %-18s S/ %7.2f = S/ %8.2f%n",
                    d.getCantidad(), nombre, d.getPrecioUnitario(), d.calcularSubtotal()));
        }
        sb.append("----------------------------------------------\n");
        sb.append(String.format(Locale.US, "Subtotal (sin IGV): S/ %.2f%n", getSubtotalSinIgv()));
        sb.append(String.format(Locale.US, "IGV (18%%):          S/ %.2f%n", getIgv()));
        sb.append(String.format(Locale.US, "TOTAL:              S/ %.2f%n", total));
        sb.append("Pago: ").append(pago == null ? "PENDIENTE" : pago.getResumen(total)).append("\n");
        return sb.toString();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public LocalDateTime getFecha() { return fecha; }
    public Cliente getCliente() { return cliente; }
    public Empleado getEmpleado() { return empleado; }
    public List<DetalleVenta> getDetalles() { return Collections.unmodifiableList(detalles); }
    public Pago getPago() { return pago; }
    public void setPago(Pago pago) { this.pago = pago; }
    public double getTotal() { return total; }
}

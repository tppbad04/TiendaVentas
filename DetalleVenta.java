package modelo;

public class DetalleVenta {
    private final Producto producto;
    private int cantidad;
    private final double precioUnitario; // se congela al momento de agregar el producto

    public DetalleVenta(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecioFinal();
    }

    public double calcularSubtotal() {
        return Math.round(precioUnitario * cantidad * 100.0) / 100.0;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
}

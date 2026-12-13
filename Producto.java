package modelo;

/** Clase abstracta de productos. Cada subclase define su precio final y su tipo. */
public abstract class Producto {
    private int id;
    private String nombre;
    private double precio;
    private int stock;

    public Producto(int id, String nombre, double precio, int stock) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
    }

    public abstract double getPrecioFinal();
    public abstract String getTipo();

    public void descontarStock(int cantidad) throws StockInsuficienteException {
        if (cantidad > stock) {
            throw new StockInsuficienteException(
                    "Stock insuficiente de " + nombre + ". Disponible: " + stock);
        }
        stock -= cantidad;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return id + " | " + nombre + " | S/ " + String.format(java.util.Locale.US, "%.2f", getPrecioFinal())
                + " | stock: " + stock + " | " + getTipo();
    }
}

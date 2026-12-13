package modelo;

public class ProductoNoPerecible extends Producto {

    public ProductoNoPerecible(int id, String nombre, double precio, int stock) {
        super(id, nombre, precio, stock);
    }

    @Override
    public double getPrecioFinal() { return getPrecio(); }

    @Override
    public String getTipo() { return "NO_PERECIBLE"; }
}

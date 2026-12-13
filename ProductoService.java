package servicio;

import dao.ProductoDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import modelo.Producto;
import modelo.ProductoNoPerecible;
import modelo.ProductoPerecible;
import util.Validador;

public class ProductoService {
    private final ProductoDAO dao = new ProductoDAO();

    public boolean registrarNoPerecible(String nombre, double precio, int stock) throws SQLException {
        Producto p = new ProductoNoPerecible(0, Validador.textoNoVacio(nombre, "nombre"),
                Validador.precio(precio), Validador.stock(stock));
        return dao.insertar(p);
    }

    public boolean registrarPerecible(String nombre, double precio, int stock,
                                      LocalDate vencimiento) throws SQLException {
        Producto p = new ProductoPerecible(0, Validador.textoNoVacio(nombre, "nombre"),
                Validador.precio(precio), Validador.stock(stock),
                Validador.fechaFutura(vencimiento));
        return dao.insertar(p);
    }

    public List<Producto> listar() throws SQLException {
        return dao.listar();
    }

    public List<Producto> listarStockBajo(int umbral) throws SQLException {
        return dao.listarStockBajo(umbral);
    }

    public Producto buscarPorId(int id) throws SQLException {
        return dao.buscarPorId(id);
    }

    /** Actualiza nombre, precio y stock. La fecha solo aplica a productos perecibles (puede ser null). */
    public boolean actualizar(int id, String nombre, double precio, int stock,
                              LocalDate nuevoVencimiento) throws SQLException {
        Producto p = dao.buscarPorId(id);
        if (p == null) {
            throw new IllegalArgumentException("No existe un producto con ID " + id + ".");
        }
        p.setNombre(Validador.textoNoVacio(nombre, "nombre"));
        p.setPrecio(Validador.precio(precio));
        p.setStock(Validador.stock(stock));
        if (p instanceof ProductoPerecible && nuevoVencimiento != null) {
            ((ProductoPerecible) p).setFechaVencimiento(Validador.fechaFutura(nuevoVencimiento));
        }
        return dao.actualizar(p);
    }

    public boolean eliminar(int id) throws SQLException {
        return dao.eliminar(id);
    }
}

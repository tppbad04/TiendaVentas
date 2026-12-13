package vista;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import modelo.Empleado;
import modelo.Producto;
import modelo.ProductoPerecible;
import servicio.ProductoService;
import util.ErroresSQL;

public class MenuProductos {
    private final ProductoService servicio = new ProductoService();

    public void mostrar(Empleado usuario) {
        boolean volver = false;
        while (!volver) {
            Consola.titulo("PRODUCTOS");
            System.out.println("1. Listar productos");
            System.out.println("2. Buscar por ID");
            if (usuario.puedeGestionarProductos()) {
                System.out.println("3. Registrar producto");
                System.out.println("4. Editar producto");
                System.out.println("5. Eliminar producto");
            }
            System.out.println("0. Volver");
            int op = Consola.entero("Opción: ");
            try {
                switch (op) {
                    case 1: imprimirTabla(servicio.listar()); break;
                    case 2: buscar(); break;
                    case 3: if (usuario.puedeGestionarProductos()) registrar(); else noDisponible(); break;
                    case 4: if (usuario.puedeGestionarProductos()) editar(); else noDisponible(); break;
                    case 5: if (usuario.puedeGestionarProductos()) eliminar(); else noDisponible(); break;
                    case 0: volver = true; break;
                    default: System.out.println("Opción no válida.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Dato inválido: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println(ErroresSQL.mensaje(e));
            }
        }
    }

    private void noDisponible() {
        System.out.println("Esta opción no está disponible para tu rol.");
    }

    private void buscar() throws SQLException {
        Producto p = servicio.buscarPorId(Consola.entero("ID del producto: "));
        System.out.println(p == null ? "No se encontró el producto." : p.toString());
    }

    private void registrar() throws SQLException {
        String nombre = Consola.texto("Nombre: ");
        double precio = Consola.decimal("Precio (S/): ");
        int stock = Consola.entero("Stock inicial: ");
        boolean perecible = Consola.confirmar("¿Es un producto perecible?");
        boolean ok;
        if (perecible) {
            LocalDate vence = Consola.fecha("Fecha de vencimiento");
            ok = servicio.registrarPerecible(nombre, precio, stock, vence);
        } else {
            ok = servicio.registrarNoPerecible(nombre, precio, stock);
        }
        System.out.println(ok ? "Producto registrado." : "No se pudo registrar el producto.");
    }

    private void editar() throws SQLException {
        int id = Consola.entero("ID del producto a editar: ");
        Producto actual = servicio.buscarPorId(id);
        if (actual == null) {
            System.out.println("No se encontró el producto.");
            return;
        }
        System.out.println("Editando: " + actual);
        String nombre = Consola.texto("Nuevo nombre (ENTER para mantener): ");
        if (nombre.isEmpty()) nombre = actual.getNombre();

        String precioTxt = Consola.texto("Nuevo precio (ENTER para mantener): ");
        double precio = precioTxt.isEmpty() ? actual.getPrecio()
                : Double.parseDouble(precioTxt.replace(',', '.'));

        String stockTxt = Consola.texto("Nuevo stock (ENTER para mantener): ");
        int stock = stockTxt.isEmpty() ? actual.getStock() : Integer.parseInt(stockTxt);

        LocalDate vence = null;
        if (actual instanceof ProductoPerecible
                && Consola.confirmar("¿Cambiar la fecha de vencimiento?")) {
            vence = Consola.fecha("Nueva fecha de vencimiento");
        }
        boolean ok = servicio.actualizar(id, nombre, precio, stock, vence);
        System.out.println(ok ? "Producto actualizado." : "No se pudo actualizar.");
    }

    private void eliminar() throws SQLException {
        int id = Consola.entero("ID del producto a eliminar: ");
        if (Consola.confirmar("¿Seguro que deseas eliminarlo?")) {
            System.out.println(servicio.eliminar(id) ? "Producto eliminado." : "No se encontró el producto.");
        }
    }

    /** Tabla de productos reutilizada por otros menús (ventas, reportes). */
    public static void imprimirTabla(List<Producto> productos) {
        if (productos.isEmpty()) {
            System.out.println("No hay productos registrados.");
            return;
        }
        Consola.linea();
        System.out.println(String.format(Locale.US, "%-4s %-22s %-13s %9s %9s %6s  %s",
                "ID", "Nombre", "Tipo", "Precio", "P.Final", "Stock", "Vence"));
        Consola.linea();
        for (Producto p : productos) {
            String vence = "-";
            if (p instanceof ProductoPerecible) {
                ProductoPerecible pp = (ProductoPerecible) p;
                vence = pp.getFechaVencimiento() + (pp.estaPorVencer() ? " (-20%)" : "");
            }
            String nombre = p.getNombre().length() > 22 ? p.getNombre().substring(0, 22) : p.getNombre();
            System.out.println(String.format(Locale.US, "%-4d %-22s %-13s %9.2f %9.2f %6d  %s",
                    p.getId(), nombre, p.getTipo(), p.getPrecio(), p.getPrecioFinal(), p.getStock(), vence));
        }
        Consola.linea();
    }
}

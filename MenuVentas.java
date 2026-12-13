package vista;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import modelo.*;
import servicio.ClienteService;
import servicio.ProductoService;
import servicio.VentaService;
import util.ErroresSQL;

/** Flujo de una nueva venta: cliente, carrito, pago y boleta. */
public class MenuVentas {
    private final ClienteService clientes = new ClienteService();
    private final ProductoService productos = new ProductoService();
    private final VentaService ventas = new VentaService();

    public void nuevaVenta(Empleado empleado) {
        try {
            Cliente cliente = elegirCliente();
            if (cliente == null) {
                return;
            }
            Venta venta = new Venta(cliente, empleado);
            List<Producto> catalogo = productos.listar();

            if (!llenarCarrito(venta, catalogo)) {
                System.out.println("Venta cancelada.");
                return;
            }
            cobrar(venta);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Dato inválido: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println(ErroresSQL.mensaje(e));
        }
    }

    private Cliente elegirCliente() throws SQLException {
        Consola.titulo("NUEVA VENTA");
        String dni = Consola.texto("DNI del cliente (ENTER = cliente general): ");
        if (dni.isEmpty()) {
            Cliente general = clientes.clienteGeneral();
            if (general == null) {
                System.out.println("Falta el cliente general (DNI 00000000). Ejecuta el script SQL.");
            }
            return general;
        }
        Cliente c = clientes.buscarPorDni(dni);
        if (c == null) {
            System.out.println("El cliente no está registrado.");
            if (Consola.confirmar("¿Registrarlo ahora?")) {
                String nombre = Consola.texto("Nombre completo: ");
                String telefono = Consola.texto("Teléfono (ENTER para omitir): ");
                clientes.registrar(nombre, dni, telefono);
                c = clientes.buscarPorDni(dni);
            }
        }
        if (c != null) {
            System.out.println("Cliente: " + c.getNombre());
        }
        return c;
    }

    /** Devuelve true si el carrito quedó listo para cobrar, false si se canceló. */
    private boolean llenarCarrito(Venta venta, List<Producto> catalogo) {
        while (true) {
            MenuProductos.imprimirTabla(catalogo);
            System.out.println("Escribe el ID del producto, 0 = ir a pagar, -1 = cancelar, -2 = quitar un producto.");
            int id = Consola.entero("ID: ");

            if (id == -1) {
                return false;
            }
            if (id == 0) {
                if (venta.estaVacia()) {
                    System.out.println("El carrito está vacío.");
                    continue;
                }
                return true;
            }
            if (id == -2) {
                int quitar = Consola.entero("ID del producto a quitar: ");
                System.out.println(venta.quitarDetalle(quitar) ? "Producto quitado." : "Ese producto no está en el carrito.");
                mostrarCarrito(venta);
                continue;
            }
            Producto p = buscar(catalogo, id);
            if (p == null) {
                System.out.println("No existe un producto con ese ID.");
                continue;
            }
            int cantidad = Consola.entero("Cantidad: ");
            try {
                venta.agregarDetalle(p, cantidad);
                mostrarCarrito(venta);
            } catch (StockInsuficienteException | IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private Producto buscar(List<Producto> catalogo, int id) {
        for (Producto p : catalogo) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    private void mostrarCarrito(Venta venta) {
        Consola.linea();
        System.out.println("CARRITO");
        for (DetalleVenta d : venta.getDetalles()) {
            System.out.println(String.format(Locale.US, "  %d x %-22s S/ %8.2f",
                    d.getCantidad(), d.getProducto().getNombre(), d.calcularSubtotal()));
        }
        System.out.println(String.format(Locale.US, "  TOTAL: S/ %.2f", venta.calcularTotal()));
        Consola.linea();
    }

    private void cobrar(Venta venta) throws SQLException {
        mostrarCarrito(venta);
        while (true) {
            Pago pago = elegirPago();
            if (pago == null) {
                System.out.println("Venta cancelada.");
                return;
            }
            try {
                ventas.finalizarVenta(venta, pago);
                System.out.println();
                System.out.println(venta.generarBoleta());
                return;
            } catch (PagoRechazadoException e) {
                System.out.println(e.getMessage());
                if (!Consola.confirmar("¿Intentar con otro medio de pago?")) {
                    System.out.println("Venta cancelada.");
                    return;
                }
            } catch (StockInsuficienteException e) {
                System.out.println("No se pudo completar la venta: " + e.getMessage());
                System.out.println("No se guardó ningún cambio. Vuelve a iniciar la venta.");
                return;
            }
        }
    }

    /** Devuelve el medio de pago elegido o null si el usuario cancela. */
    private Pago elegirPago() {
        System.out.println("Medio de pago: 1 = Efectivo, 2 = Tarjeta, 3 = Yape, 0 = Cancelar");
        int op = Consola.entero("Opción: ");
        switch (op) {
            case 1:
                return new PagoEfectivo(Consola.decimal("Monto entregado (S/): "));
            case 2:
                return new PagoTarjeta(Consola.texto("Últimos 4 dígitos de la tarjeta: "));
            case 3:
                String celular = Consola.texto("Celular (9 dígitos): ");
                String codigo = Consola.texto("Código de aprobación (6 dígitos): ");
                return new PagoYape(celular, codigo);
            case 0:
                return null;
            default:
                System.out.println("Opción no válida.");
                return elegirPago();
        }
    }
}

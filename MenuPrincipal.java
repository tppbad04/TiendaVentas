package vista;

import java.sql.SQLException;
import modelo.Empleado;
import servicio.EmpleadoService;
import util.ErroresSQL;

public class MenuPrincipal {
    private static final int MAX_INTENTOS = 3;

    private final EmpleadoService empleadoService = new EmpleadoService();
    private final MenuVentas menuVentas = new MenuVentas();
    private final MenuClientes menuClientes = new MenuClientes();
    private final MenuProductos menuProductos = new MenuProductos();
    private final MenuReportes menuReportes = new MenuReportes();
    private final MenuEmpleados menuEmpleados = new MenuEmpleados();

    public void iniciar() {
        try {
            Consola.titulo("SISTEMA DE VENTAS - TIENDA");
            Empleado usuario = login();
            if (usuario == null) {
                System.out.println("No se pudo iniciar sesión. Hasta luego.");
                return;
            }
            System.out.println("Bienvenido, " + usuario.getNombre() + " (" + usuario.getRol() + ")");
            menu(usuario);
        } catch (IllegalStateException e) {
            System.out.println("\nSe cerró la entrada de datos. Fin del programa.");
        }
    }

    private Empleado login() {
        for (int intento = 1; intento <= MAX_INTENTOS; intento++) {
            String usuario = Consola.texto("Usuario: ");
            String clave = Consola.texto("Clave: ");
            try {
                Empleado e = empleadoService.login(usuario, clave);
                if (e != null) {
                    return e;
                }
                System.out.println("Usuario o clave incorrectos (" + intento + "/" + MAX_INTENTOS + ").");
            } catch (SQLException ex) {
                System.out.println(ErroresSQL.mensaje(ex));
                return null;
            }
        }
        return null;
    }

    private void menu(Empleado usuario) {
        boolean salir = false;
        while (!salir) {
            Consola.titulo("MENÚ PRINCIPAL");
            System.out.println("1. Nueva venta");
            System.out.println("2. Clientes");
            System.out.println("3. Productos");
            if (usuario.puedeVerReportes()) {
                System.out.println("4. Reportes");
            }
            if (usuario.puedeGestionarEmpleados()) {
                System.out.println("5. Empleados");
            }
            System.out.println("0. Cerrar sesión");
            int op = Consola.entero("Opción: ");
            switch (op) {
                case 1: menuVentas.nuevaVenta(usuario); break;
                case 2: menuClientes.mostrar(); break;
                case 3: menuProductos.mostrar(usuario); break;
                case 4:
                    if (usuario.puedeVerReportes()) menuReportes.mostrar();
                    else System.out.println("Opción no disponible para tu rol.");
                    break;
                case 5:
                    if (usuario.puedeGestionarEmpleados()) menuEmpleados.mostrar();
                    else System.out.println("Opción no disponible para tu rol.");
                    break;
                case 0: salir = true; break;
                default: System.out.println("Opción no válida.");
            }
        }
        System.out.println("Sesión cerrada. ¡Hasta pronto!");
    }
}

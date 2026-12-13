package vista;

import java.sql.SQLException;
import servicio.EmpleadoService;
import util.ErroresSQL;

public class MenuEmpleados {
    private final EmpleadoService servicio = new EmpleadoService();

    public void mostrar() {
        boolean volver = false;
        while (!volver) {
            Consola.titulo("EMPLEADOS");
            System.out.println("1. Registrar empleado");
            System.out.println("2. Listar empleados");
            System.out.println("0. Volver");
            int op = Consola.entero("Opción: ");
            try {
                switch (op) {
                    case 1: registrar(); break;
                    case 2: servicio.listar().forEach(e ->
                            System.out.println(e.getId() + " | " + e.getNombre()
                                    + " | usuario: " + e.getUsuario() + " | rol: " + e.getRol())); break;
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

    private void registrar() throws SQLException {
        String nombre = Consola.texto("Nombre completo: ");
        String dni = Consola.texto("DNI (8 dígitos): ");
        String telefono = Consola.texto("Teléfono (ENTER para omitir): ");
        String usuario = Consola.texto("Usuario: ");
        String clave = Consola.texto("Clave (mínimo 6 caracteres): ");
        int rolOp = Consola.entero("Rol (1 = Administrador, 2 = Vendedor): ");
        String rol = rolOp == 1 ? "ADMIN" : rolOp == 2 ? "VENDEDOR" : "";
        System.out.println(servicio.registrar(nombre, dni, telefono, usuario, clave, rol)
                ? "Empleado registrado." : "No se pudo registrar el empleado.");
    }
}

package vista;

import java.sql.SQLException;
import modelo.Cliente;
import servicio.ClienteService;
import util.ErroresSQL;

public class MenuClientes {
    private final ClienteService servicio = new ClienteService();

    public void mostrar() {
        boolean volver = false;
        while (!volver) {
            Consola.titulo("CLIENTES");
            System.out.println("1. Registrar cliente");
            System.out.println("2. Listar clientes");
            System.out.println("3. Buscar por DNI");
            System.out.println("0. Volver");
            int op = Consola.entero("Opción: ");
            try {
                switch (op) {
                    case 1: registrar(); break;
                    case 2: servicio.listar().forEach(System.out::println); break;
                    case 3: buscar(); break;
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
        System.out.println(servicio.registrar(nombre, dni, telefono)
                ? "Cliente registrado." : "No se pudo registrar el cliente.");
    }

    private void buscar() throws SQLException {
        Cliente c = servicio.buscarPorDni(Consola.texto("DNI: "));
        System.out.println(c == null ? "No se encontró el cliente." : c.toString());
    }
}

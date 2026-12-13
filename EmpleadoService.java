package servicio;

import dao.EmpleadoDAO;
import java.sql.SQLException;
import java.util.List;
import modelo.Administrador;
import modelo.Empleado;
import modelo.Vendedor;
import util.Seguridad;
import util.Validador;

public class EmpleadoService {
    private final EmpleadoDAO dao = new EmpleadoDAO();

    /** Inicia sesión comparando el hash SHA-256 de la clave. Devuelve null si falla. */
    public Empleado login(String usuario, String clave) throws SQLException {
        if (usuario == null || usuario.trim().isEmpty() || clave == null || clave.isEmpty()) {
            return null;
        }
        return dao.login(usuario.trim(), Seguridad.hash(clave));
    }

    public boolean registrar(String nombre, String dni, String telefono,
                             String usuario, String clave, String rol) throws SQLException {
        String n = Validador.textoNoVacio(nombre, "nombre");
        String d = Validador.dni(dni);
        String t = Validador.telefonoOpcional(telefono);
        String u = Validador.textoNoVacio(usuario, "usuario");
        if (!u.matches("[A-Za-z0-9_]{4,30}")) {
            throw new IllegalArgumentException(
                    "El usuario debe tener de 4 a 30 caracteres (letras, números o guion bajo).");
        }
        if (clave == null || clave.length() < 6) {
            throw new IllegalArgumentException("La clave debe tener al menos 6 caracteres.");
        }
        String hash = Seguridad.hash(clave);

        Empleado e;
        if ("ADMIN".equals(rol)) {
            e = new Administrador(0, n, d, t, u, hash);
        } else if ("VENDEDOR".equals(rol)) {
            e = new Vendedor(0, n, d, t, u, hash);
        } else {
            throw new IllegalArgumentException("Rol no válido.");
        }
        return dao.insertar(e);
    }

    public List<Empleado> listar() throws SQLException {
        return dao.listar();
    }
}

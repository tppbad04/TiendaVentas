package servicio;

import dao.ClienteDAO;
import java.sql.SQLException;
import java.util.List;
import modelo.Cliente;
import util.Validador;

public class ClienteService {
    private final ClienteDAO dao = new ClienteDAO();

    public boolean registrar(String nombre, String dni, String telefono) throws SQLException {
        Cliente c = new Cliente(0, Validador.textoNoVacio(nombre, "nombre"),
                Validador.dni(dni), Validador.telefonoOpcional(telefono));
        return dao.insertar(c);
    }

    public List<Cliente> listar() throws SQLException {
        return dao.listar();
    }

    public Cliente buscarPorDni(String dni) throws SQLException {
        return dao.buscarPorDni(Validador.dni(dni));
    }

    /** Cliente genérico para ventas sin datos del comprador. */
    public Cliente clienteGeneral() throws SQLException {
        return dao.buscarPorDni(Cliente.DNI_CLIENTE_GENERAL);
    }
}

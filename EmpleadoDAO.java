package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelo.Administrador;
import modelo.Empleado;
import modelo.Vendedor;
import util.ConexionBD;

public class EmpleadoDAO implements CRUD<Empleado> {

    private static final String SELECT =
            "SELECT id, nombre, dni, telefono, usuario, clave, rol FROM Empleado ";

    @Override
    public boolean insertar(Empleado e) throws SQLException {
        String sql = "INSERT INTO Empleado (nombre, dni, telefono, usuario, clave, rol) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getDni());
            ps.setString(3, e.getTelefono());
            ps.setString(4, e.getUsuario());
            ps.setString(5, e.getClave());
            ps.setString(6, e.getRol());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Empleado> listar() throws SQLException {
        List<Empleado> lista = new ArrayList<>();
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(SELECT + "ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public Empleado buscarPorId(int id) throws SQLException {
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    /** Devuelve el empleado si usuario y hash de clave coinciden; si no, null. */
    public Empleado login(String usuario, String claveHash) throws SQLException {
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE usuario = ? AND clave = ?")) {
            ps.setString(1, usuario);
            ps.setString(2, claveHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public boolean actualizar(Empleado e) throws SQLException {
        String sql = "UPDATE Empleado SET nombre = ?, dni = ?, telefono = ?, rol = ? WHERE id = ?";
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getDni());
            ps.setString(3, e.getTelefono());
            ps.setString(4, e.getRol());
            ps.setInt(5, e.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int id) throws SQLException {
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement("DELETE FROM Empleado WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Empleado mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nombre = rs.getString("nombre");
        String dni = rs.getString("dni");
        String telefono = rs.getString("telefono");
        String usuario = rs.getString("usuario");
        String clave = rs.getString("clave");

        if (rs.getString("rol").equals("ADMIN")) {
            return new Administrador(id, nombre, dni, telefono, usuario, clave);
        }
        return new Vendedor(id, nombre, dni, telefono, usuario, clave);
    }
}

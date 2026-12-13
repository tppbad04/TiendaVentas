package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelo.Cliente;
import util.ConexionBD;

public class ClienteDAO implements CRUD<Cliente> {

    private static final String SELECT = "SELECT id, nombre, dni, telefono FROM Cliente ";

    @Override
    public boolean insertar(Cliente c) throws SQLException {
        String sql = "INSERT INTO Cliente (nombre, dni, telefono) VALUES (?, ?, ?)";
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDni());
            ps.setString(3, c.getTelefono());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Cliente> listar() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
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
    public Cliente buscarPorId(int id) throws SQLException {
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Cliente buscarPorDni(String dni) throws SQLException {
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE dni = ?")) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public boolean actualizar(Cliente c) throws SQLException {
        String sql = "UPDATE Cliente SET nombre = ?, dni = ?, telefono = ? WHERE id = ?";
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDni());
            ps.setString(3, c.getTelefono());
            ps.setInt(4, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int id) throws SQLException {
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement("DELETE FROM Cliente WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(rs.getInt("id"), rs.getString("nombre"),
                rs.getString("dni"), rs.getString("telefono"));
    }
}

package dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.Producto;
import modelo.ProductoNoPerecible;
import modelo.ProductoPerecible;
import util.ConexionBD;

public class ProductoDAO implements CRUD<Producto> {

    @Override
    public boolean insertar(Producto p) throws SQLException {
        Connection cn = ConexionBD.getConexion();
        try (CallableStatement cs = cn.prepareCall("{call sp_insertar_producto(?,?,?,?,?)}")) {
            cs.setString(1, p.getNombre());
            cs.setDouble(2, p.getPrecio());
            cs.setInt(3, p.getStock());
            cs.setString(4, p.getTipo());
            asignarFecha(cs, 5, p);
            return cs.executeUpdate() > 0;
        }
    }

    @Override
    public List<Producto> listar() throws SQLException {
        return ejecutarLista("{call sp_listar_productos}", null);
    }

    public List<Producto> listarStockBajo(int umbral) throws SQLException {
        return ejecutarLista("{call sp_productos_stock_bajo(?)}", umbral);
    }

    @Override
    public Producto buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, precio, stock, tipo, fecha_vencimiento "
                + "FROM Producto WHERE id = ?";
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public boolean actualizar(Producto p) throws SQLException {
        String sql = "UPDATE Producto SET nombre = ?, precio = ?, stock = ?, "
                + "fecha_vencimiento = ? WHERE id = ?";
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setDouble(2, p.getPrecio());
            ps.setInt(3, p.getStock());
            asignarFecha(ps, 4, p);
            ps.setInt(5, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int id) throws SQLException {
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement("DELETE FROM Producto WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Producto> ejecutarLista(String llamada, Integer parametro) throws SQLException {
        List<Producto> lista = new ArrayList<>();
        Connection cn = ConexionBD.getConexion();
        try (CallableStatement cs = cn.prepareCall(llamada)) {
            if (parametro != null) {
                cs.setInt(1, parametro);
            }
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private void asignarFecha(PreparedStatement ps, int indice, Producto p) throws SQLException {
        if (p instanceof ProductoPerecible) {
            LocalDate f = ((ProductoPerecible) p).getFechaVencimiento();
            ps.setDate(indice, Date.valueOf(f));
        } else {
            ps.setNull(indice, Types.DATE);
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nombre = rs.getString("nombre");
        double precio = rs.getDouble("precio");
        int stock = rs.getInt("stock");
        String tipo = rs.getString("tipo");

        if (tipo.equals("PERECIBLE")) {
            LocalDate vencimiento = rs.getDate("fecha_vencimiento").toLocalDate();
            return new ProductoPerecible(id, nombre, precio, stock, vencimiento);
        }
        return new ProductoNoPerecible(id, nombre, precio, stock);
    }
}

package dao;

import java.sql.*;
import modelo.DetalleVenta;
import modelo.StockInsuficienteException;
import modelo.Venta;
import util.ConexionBD;

public class VentaDAO {

    /**
     * Guarda la venta, sus detalles y descuenta el stock en UNA sola transacción.
     * Si algo falla, se revierte todo (rollback) y la base queda como estaba.
     */
    public void insertar(Venta v) throws SQLException, StockInsuficienteException {
        Connection cn = ConexionBD.getConexion();
        boolean autoCommitOriginal = cn.getAutoCommit();
        try {
            cn.setAutoCommit(false);

            String sqlVenta = "INSERT INTO Venta (id_cliente, id_empleado, metodo_pago, total) "
                    + "VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = cn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, v.getCliente().getId());
                ps.setInt(2, v.getEmpleado().getId());
                ps.setString(3, v.getPago().getNombre());
                ps.setDouble(4, v.getTotal());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        v.setId(keys.getInt(1));
                    }
                }
            }

            String sqlDetalle = "INSERT INTO DetalleVenta (id_venta, id_producto, cantidad, subtotal) "
                    + "VALUES (?, ?, ?, ?)";
            // La condición stock >= ? evita stock negativo si dos ventas compiten por el último producto.
            String sqlStock = "UPDATE Producto SET stock = stock - ? WHERE id = ? AND stock >= ?";

            try (PreparedStatement psDet = cn.prepareStatement(sqlDetalle);
                 PreparedStatement psStock = cn.prepareStatement(sqlStock)) {
                for (DetalleVenta d : v.getDetalles()) {
                    psDet.setInt(1, v.getId());
                    psDet.setInt(2, d.getProducto().getId());
                    psDet.setInt(3, d.getCantidad());
                    psDet.setDouble(4, d.calcularSubtotal());
                    psDet.executeUpdate();

                    psStock.setInt(1, d.getCantidad());
                    psStock.setInt(2, d.getProducto().getId());
                    psStock.setInt(3, d.getCantidad());
                    if (psStock.executeUpdate() == 0) {
                        throw new StockInsuficienteException(
                                "Stock insuficiente de " + d.getProducto().getNombre());
                    }
                }
            }

            cn.commit();
        } catch (SQLException | StockInsuficienteException e) {
            cn.rollback();
            throw e;
        } finally {
            cn.setAutoCommit(autoCommitOriginal);
        }
    }
}

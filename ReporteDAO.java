package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import util.ConexionBD;

/** Consultas de solo lectura para los reportes. */
public class ReporteDAO {

    /** Devuelve {cantidad de ventas, total vendido} del día de hoy. */
    public double[] resumenDelDia() throws SQLException {
        String sql = "SELECT COUNT(*) AS cantidad, ISNULL(SUM(total), 0) AS total FROM Venta "
                + "WHERE CAST(fecha AS DATE) = CAST(GETDATE() AS DATE)";
        Connection cn = ConexionBD.getConexion();
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? new double[]{rs.getInt("cantidad"), rs.getDouble("total")}
                             : new double[]{0, 0};
        }
    }

    /** Filas {fecha, cantidad de ventas, total} de los últimos N días. */
    public List<String[]> ventasPorDia(int dias) throws SQLException {
        List<String[]> filas = new ArrayList<>();
        Connection cn = ConexionBD.getConexion();
        try (CallableStatement cs = cn.prepareCall("{call sp_ventas_por_dia(?)}")) {
            cs.setInt(1, dias);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    filas.add(new String[]{
                        rs.getDate("dia").toString(),
                        String.valueOf(rs.getInt("cantidad")),
                        String.format(Locale.US, "%.2f", rs.getDouble("total"))});
                }
            }
        }
        return filas;
    }

    /** Filas {producto, unidades vendidas, monto} de los N productos más vendidos. */
    public List<String[]> productosMasVendidos(int top) throws SQLException {
        List<String[]> filas = new ArrayList<>();
        Connection cn = ConexionBD.getConexion();
        try (CallableStatement cs = cn.prepareCall("{call sp_productos_mas_vendidos(?)}")) {
            cs.setInt(1, top);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    filas.add(new String[]{
                        rs.getString("nombre"),
                        String.valueOf(rs.getInt("unidades")),
                        String.format(Locale.US, "%.2f", rs.getDouble("monto"))});
                }
            }
        }
        return filas;
    }
}

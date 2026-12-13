package servicio;

import dao.ReporteDAO;
import java.sql.SQLException;
import java.util.List;

public class ReporteService {
    private final ReporteDAO dao = new ReporteDAO();

    public double[] resumenDelDia() throws SQLException {
        return dao.resumenDelDia();
    }

    public List<String[]> ventasPorDia(int dias) throws SQLException {
        return dao.ventasPorDia(dias);
    }

    public List<String[]> productosMasVendidos(int top) throws SQLException {
        return dao.productosMasVendidos(top);
    }
}

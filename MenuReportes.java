package vista;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import servicio.ProductoService;
import servicio.ReporteService;
import util.ErroresSQL;

public class MenuReportes {
    private static final int UMBRAL_STOCK_BAJO = 5;

    private final ReporteService reportes = new ReporteService();
    private final ProductoService productos = new ProductoService();

    public void mostrar() {
        boolean volver = false;
        while (!volver) {
            Consola.titulo("REPORTES");
            System.out.println("1. Resumen de ventas de hoy");
            System.out.println("2. Ventas de los últimos 7 días");
            System.out.println("3. Productos más vendidos (top 5)");
            System.out.println("4. Productos con stock bajo (<= " + UMBRAL_STOCK_BAJO + ")");
            System.out.println("0. Volver");
            int op = Consola.entero("Opción: ");
            try {
                switch (op) {
                    case 1: resumenHoy(); break;
                    case 2: imprimir("Fecha", "Ventas", "Total (S/)", reportes.ventasPorDia(7)); break;
                    case 3: imprimir("Producto", "Unidades", "Monto (S/)", reportes.productosMasVendidos(5)); break;
                    case 4: MenuProductos.imprimirTabla(productos.listarStockBajo(UMBRAL_STOCK_BAJO)); break;
                    case 0: volver = true; break;
                    default: System.out.println("Opción no válida.");
                }
            } catch (SQLException e) {
                System.out.println(ErroresSQL.mensaje(e));
            }
        }
    }

    private void resumenHoy() throws SQLException {
        double[] r = reportes.resumenDelDia();
        System.out.println(String.format(Locale.US,
                "Ventas realizadas hoy: %d | Total vendido: S/ %.2f", (int) r[0], r[1]));
    }

    private void imprimir(String c1, String c2, String c3, List<String[]> filas) {
        if (filas.isEmpty()) {
            System.out.println("No hay datos para mostrar.");
            return;
        }
        Consola.linea();
        System.out.println(String.format("%-28s %10s %14s", c1, c2, c3));
        Consola.linea();
        for (String[] f : filas) {
            System.out.println(String.format("%-28s %10s %14s", f[0], f[1], f[2]));
        }
        Consola.linea();
    }
}

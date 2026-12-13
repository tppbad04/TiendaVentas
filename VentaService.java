package servicio;

import dao.VentaDAO;
import java.sql.SQLException;
import modelo.DetalleVenta;
import modelo.Pago;
import modelo.PagoRechazadoException;
import modelo.StockInsuficienteException;
import modelo.Venta;

/** Orquesta el flujo de una venta: validar, cobrar, guardar y actualizar el stock en memoria. */
public class VentaService {
    private final VentaDAO ventaDAO = new VentaDAO();

    public void finalizarVenta(Venta venta, Pago pago)
            throws SQLException, StockInsuficienteException, PagoRechazadoException {

        if (venta.estaVacia()) {
            throw new IllegalStateException("La venta no tiene productos.");
        }

        double total = venta.calcularTotal();
        if (!pago.procesar(total)) {
            throw new PagoRechazadoException("El pago fue rechazado o el monto es insuficiente.");
        }

        venta.setPago(pago);
        ventaDAO.insertar(venta); // transacción: venta + detalles + stock

        // Sincroniza el stock en memoria con lo que ya se descontó en la base de datos.
        for (DetalleVenta d : venta.getDetalles()) {
            d.getProducto().descontarStock(d.getCantidad());
        }
    }
}

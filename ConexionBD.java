package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexión única a SQL Server (patrón Singleton).
 * Edita USUARIO y CLAVE con los datos de tu instancia de SQL Server.
 */
public class ConexionBD {

    private static final String SERVIDOR = "localhost";
    private static final String PUERTO = "1433";
    private static final String BASE_DATOS = "TiendaDB";
    private static final String USUARIO = "sa";          // <-- cambiar
    private static final String CLAVE = "miguelito";    // <-- cambiar

    private static Connection conexion;

    private ConexionBD() {
    }

    public static Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            String url = "jdbc:sqlserver://" + SERVIDOR + ":" + PUERTO + ";"
                    + "databaseName=" + BASE_DATOS + ";"
                    + "encrypt=true;trustServerCertificate=true;";
            conexion = DriverManager.getConnection(url, USUARIO, CLAVE);
        }
        return conexion;
    }

    public static void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.out.println("No se pudo cerrar la conexión: " + e.getMessage());
        }
    }
}

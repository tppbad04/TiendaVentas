package util;

import java.sql.SQLException;

/** Traduce errores técnicos de SQL Server a mensajes comprensibles. */
public class ErroresSQL {

    private ErroresSQL() {
    }

    public static String mensaje(SQLException e) {
        switch (e.getErrorCode()) {
            case 2627:
            case 2601:
                return "Ya existe un registro con ese DNI o usuario.";
            case 547:
                return "Operación no permitida: el registro está en uso o el valor no es válido.";
            case 18456:
            case 4060:
                return "No se pudo iniciar sesión en SQL Server. Revisa USUARIO y CLAVE en ConexionBD.";
            default:
                return "Error de base de datos: " + e.getMessage();
        }
    }
}

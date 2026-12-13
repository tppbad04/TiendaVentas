package dao;

import java.sql.SQLException;
import java.util.List;

/** Operaciones básicas que implementa cada DAO. */
public interface CRUD<T> {
    boolean insertar(T obj) throws SQLException;
    List<T> listar() throws SQLException;
    T buscarPorId(int id) throws SQLException;
    boolean actualizar(T obj) throws SQLException;
    boolean eliminar(int id) throws SQLException;
}

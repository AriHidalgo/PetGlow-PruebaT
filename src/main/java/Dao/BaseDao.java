package dao;

import java.sql.SQLException;

public interface BaseDao<T> {

    void guardar(T objeto) throws SQLException;      // INSERT
    void actualizar(T objeto) throws SQLException;   // UPDATE (RF4)
    void eliminar(T objeto) throws SQLException;     // DELETE (RF5)
}

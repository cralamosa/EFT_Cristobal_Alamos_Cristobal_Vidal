package cl.motorsur.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Contrato CRUD común a todas las entidades (patrón DAO).
 * La capa de interfaz depende de estas interfaces, nunca de JDBC.
 *
 * @param <T>  entidad
 * @param <ID> tipo de su clave (patente, RUT, ...)
 */
public interface GenericDAO<T, ID> {
    List<T> listar() throws SQLException;

    Optional<T> buscarPorId(ID id) throws SQLException;

    void insertar(T entidad) throws SQLException;

    void actualizar(T entidad) throws SQLException;

    /** @return true si existía y fue eliminada. */
    boolean eliminar(ID id) throws SQLException;
}

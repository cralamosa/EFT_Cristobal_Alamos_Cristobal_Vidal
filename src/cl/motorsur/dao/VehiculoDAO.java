package cl.motorsur.dao;

import cl.motorsur.model.Vehiculo;
import java.sql.SQLException;
import java.util.List;

public interface VehiculoDAO extends GenericDAO<Vehiculo, String> {
    int MAX_VEHICULOS = 3; // R2: máximo de vehículos por propietario

    /** Búsqueda por patente, RUT o nombre del propietario (RF3). */
    List<Vehiculo> buscar(String texto) throws SQLException;

    /** Sobrecarga: igual que {@link #buscar(String)} pero restringida a un tipo (AUTO, MOTOCICLETA, CAMION). Tipo nulo o vacío = todos. */
    List<Vehiculo> buscar(String texto, String tipo) throws SQLException;
}

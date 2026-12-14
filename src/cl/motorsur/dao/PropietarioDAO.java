package cl.motorsur.dao;

import cl.motorsur.model.Propietario;
import cl.motorsur.model.ResumenPropietario;
import java.sql.SQLException;
import java.util.List;

public interface PropietarioDAO extends GenericDAO<Propietario, String> {
    /** Cada propietario con su cantidad de vehículos. */
    List<ResumenPropietario> resumen() throws SQLException;
}

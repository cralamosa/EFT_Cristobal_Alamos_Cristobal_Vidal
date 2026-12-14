package cl.motorsur.dao;

import cl.motorsur.config.ConexionDB;
import cl.motorsur.model.Propietario;
import cl.motorsur.model.ResumenPropietario;
import java.sql.*;
import java.util.*;

/** Implementación JDBC (MySQL) de {@link PropietarioDAO}. */
public class PropietarioDAOImpl implements PropietarioDAO {

    @Override
    public List<Propietario> listar() throws SQLException {
        try (Connection c = ConexionDB.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT rut, nombre_completo, telefono FROM propietario ORDER BY nombre_completo");
             ResultSet r = ps.executeQuery()) {
            List<Propietario> lista = new ArrayList<>();
            while (r.next()) lista.add(mapear(r));
            return lista;
        }
    }

    @Override
    public Optional<Propietario> buscarPorId(String rut) throws SQLException {
        try (Connection c = ConexionDB.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT rut, nombre_completo, telefono FROM propietario WHERE rut = ?")) {
            ps.setString(1, rut);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? Optional.of(mapear(r)) : Optional.empty();
            }
        }
    }

    @Override
    public void insertar(Propietario p) throws SQLException {
        try (Connection c = ConexionDB.obtenerConexion()) {
            Jdbc.ejecutar(c, "INSERT INTO propietario (rut, nombre_completo, telefono) VALUES (?,?,?)",
                    p.rut(), p.nombre(), p.telefono());
        }
    }

    @Override
    public void actualizar(Propietario p) throws SQLException {
        try (Connection c = ConexionDB.obtenerConexion()) {
            if (Jdbc.ejecutar(c, "UPDATE propietario SET nombre_completo = ?, telefono = ? WHERE rut = ?",
                    p.nombre(), p.telefono(), p.rut()) == 0)
                throw new SQLException("El propietario ya no existe.");
        }
    }

    /** Falla (FK RESTRICT) si el propietario aún tiene vehículos. */
    @Override
    public boolean eliminar(String rut) throws SQLException {
        try (Connection c = ConexionDB.obtenerConexion()) {
            return Jdbc.ejecutar(c, "DELETE FROM propietario WHERE rut = ?", rut) > 0;
        }
    }

    @Override
    public List<ResumenPropietario> resumen() throws SQLException {
        try (Connection c = ConexionDB.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT p.rut, p.nombre_completo, p.telefono, COUNT(v.patente) AS total "
                     + "FROM propietario p LEFT JOIN vehiculo v ON v.id_propietario = p.id_propietario "
                     + "GROUP BY p.id_propietario, p.rut, p.nombre_completo, p.telefono "
                     + "ORDER BY p.nombre_completo");
             ResultSet r = ps.executeQuery()) {
            List<ResumenPropietario> lista = new ArrayList<>();
            while (r.next()) lista.add(new ResumenPropietario(mapear(r), r.getInt("total")));
            return lista;
        }
    }

    private static Propietario mapear(ResultSet r) throws SQLException {
        return new Propietario(r.getString("rut"), r.getString("nombre_completo"), r.getString("telefono"));
    }
}

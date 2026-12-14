package cl.motorsur.dao;

import cl.motorsur.config.ConexionDB;
import cl.motorsur.model.*;
import java.sql.*;
import java.util.*;

/** Implementación JDBC (MySQL) de {@link VehiculoDAO}. */
public class VehiculoDAOImpl implements VehiculoDAO {

    private static final String BASE = "SELECT v.*, e.id_estado FROM vw_vehiculos_mantencion v "
            + "JOIN estado_servicio e ON e.nombre_estado = v.estado ";

    @Override
    public List<Vehiculo> listar() throws SQLException {
        return buscar("");
    }

    @Override
    public List<Vehiculo> buscar(String texto) throws SQLException {
        return buscar(texto, null);
    }

    @Override
    public List<Vehiculo> buscar(String texto, String tipo) throws SQLException {
        boolean filtrar = tipo != null && !tipo.isBlank();
        String sql = BASE + "WHERE (v.patente LIKE ? OR v.rut_propietario LIKE ? OR v.nombre_propietario LIKE ?) "
                + (filtrar ? "AND v.tipo_vehiculo = ? " : "") + "ORDER BY v.patente";
        try (Connection c = ConexionDB.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) ps.setString(i, "%" + texto.trim() + "%");
            if (filtrar) ps.setString(4, tipo);
            try (ResultSet r = ps.executeQuery()) {
                List<Vehiculo> lista = new ArrayList<>();
                while (r.next()) lista.add(mapear(r));
                return lista;
            }
        }
    }

    @Override
    public Optional<Vehiculo> buscarPorId(String patente) throws SQLException {
        try (Connection c = ConexionDB.obtenerConexion();
             PreparedStatement ps = c.prepareStatement(BASE + "WHERE v.patente = ?")) {
            ps.setString(1, patente);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? Optional.of(mapear(r)) : Optional.empty();
            }
        }
    }

    @Override
    public void insertar(Vehiculo v) throws SQLException {
        Jdbc.transaccion(c -> {
            int dueno = propietario(c, v.getPropietario());
            validarLimite(c, dueno, v.getPatente());
            Jdbc.ejecutar(c, "INSERT INTO vehiculo (patente, id_propietario, id_estado, tipo_vehiculo, marca, modelo, "
                    + "anio_fabricacion, kilometraje) VALUES (?,?,?,?,?,?,?,?)",
                    v.getPatente(), dueno, v.getIdEstado(), v.getTipo(), v.getMarca(), v.getModelo(),
                    v.getAnio(), v.getKilometraje());
            Object[] d = v.datosEspecificos();
            Jdbc.ejecutar(c, "INSERT INTO " + v.getTipo().toLowerCase() + " VALUES (?,?,?)", v.getPatente(), d[0], d[1]);
        });
    }

    @Override
    public void actualizar(Vehiculo v) throws SQLException {
        Jdbc.transaccion(c -> {
            int dueno = propietario(c, v.getPropietario());
            validarLimite(c, dueno, v.getPatente());
            if (Jdbc.ejecutar(c, "UPDATE vehiculo SET id_propietario=?, id_estado=?, marca=?, modelo=?, "
                    + "anio_fabricacion=?, kilometraje=? WHERE patente=? AND tipo_vehiculo=?",
                    dueno, v.getIdEstado(), v.getMarca(), v.getModelo(), v.getAnio(),
                    v.getKilometraje(), v.getPatente(), v.getTipo()) == 0)
                throw new SQLException("El vehículo ya no existe.");
            String set = switch (v.getTipo()) {
                case "AUTO" -> "auto SET cantidad_puertas=?, combustible=?";
                case "MOTOCICLETA" -> "motocicleta SET cilindrada=?, tipo_uso=?";
                default -> "camion SET capacidad_carga_ton=?, cantidad_ejes=?";
            };
            Object[] d = v.datosEspecificos();
            Jdbc.ejecutar(c, "UPDATE " + set + " WHERE patente=?", d[0], d[1], v.getPatente());
        });
    }

    @Override
    public boolean eliminar(String patente) throws SQLException {
        try (Connection c = ConexionDB.obtenerConexion()) {
            return Jdbc.ejecutar(c, "DELETE FROM vehiculo WHERE patente = ?", patente) > 0;
        }
    }

    private static Vehiculo mapear(ResultSet r) throws SQLException {
        String pat = r.getString("patente"), ma = r.getString("marca"), mo = r.getString("modelo");
        int anio = r.getInt("anio_fabricacion"), km = r.getInt("kilometraje"), est = r.getInt("id_estado");
        Propietario p = new Propietario(r.getString("rut_propietario"),
                r.getString("nombre_propietario"), r.getString("telefono_propietario"));
        return switch (r.getString("tipo_vehiculo")) {
            case "AUTO" -> new Auto(pat, ma, mo, anio, km, est, p,
                    r.getInt("cantidad_puertas"), r.getString("combustible"));
            case "MOTOCICLETA" -> new Motocicleta(pat, ma, mo, anio, km, est, p,
                    r.getInt("cilindrada"), r.getString("tipo_uso"));
            default -> new Camion(pat, ma, mo, anio, km, est, p,
                    r.getDouble("capacidad_carga_ton"), r.getInt("cantidad_ejes"));
        };
    }

    /** Devuelve el id del propietario; lo crea si el RUT es nuevo y actualiza sus datos si ya existe. */
    private int propietario(Connection c, Propietario p) throws SQLException {
        Jdbc.ejecutar(c, "INSERT INTO propietario (rut, nombre_completo, telefono) VALUES (?,?,?) "
                + "ON DUPLICATE KEY UPDATE nombre_completo=?, telefono=?",
                p.rut(), p.nombre(), p.telefono(), p.nombre(), p.telefono());
        try (PreparedStatement ps = c.prepareStatement("SELECT id_propietario FROM propietario WHERE rut=? FOR UPDATE")) {
            ps.setString(1, p.rut());
            try (ResultSet r = ps.executeQuery()) {
                r.next();
                return r.getInt(1);
            }
        }
    }

    private void validarLimite(Connection c, int dueno, String patente) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM vehiculo WHERE id_propietario=? AND patente<>?")) {
            ps.setInt(1, dueno);
            ps.setString(2, patente);
            try (ResultSet r = ps.executeQuery()) {
                r.next();
                if (r.getInt(1) >= MAX_VEHICULOS)
                    throw new SQLException("El propietario ya tiene " + MAX_VEHICULOS + " vehículos.");
            }
        }
    }
}

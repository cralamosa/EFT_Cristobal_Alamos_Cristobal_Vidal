package cl.motorsur.dao;

import cl.motorsur.config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** Utilidades JDBC compartidas por las implementaciones de DAO. */
final class Jdbc {
    private Jdbc() { }

    interface Operacion { void ejecutar(Connection c) throws SQLException; }

    static int ejecutar(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            return ps.executeUpdate();
        }
    }

    static void transaccion(Operacion op) throws SQLException {
        try (Connection c = ConexionDB.obtenerConexion()) {
            c.setAutoCommit(false);
            try {
                op.ejecutar(c);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}

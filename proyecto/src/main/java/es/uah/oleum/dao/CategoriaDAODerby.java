package es.uah.oleum.dao;

import es.uah.oleum.config.ConexionBD;
import es.uah.oleum.model.Categoria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Consultas y cambios de categorías con JDBC. */
public class CategoriaDAODerby implements CategoriaDAO {

    private static final String SELECT = "SELECT id, nombre, descripcion, activo FROM categoria";

    @Override
    public List<Categoria> listarActivas() {
        return consultar(SELECT + " WHERE activo = TRUE ORDER BY id");
    }

    @Override
    public List<Categoria> listarTodas() {
        return consultar(SELECT + " ORDER BY id");
    }

    @Override
    public Optional<Categoria> buscarPorId(int id) {
        return consultar(SELECT + " WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public Map<Integer, Integer> contarProductosActivos() {
        String sql = "SELECT categoria_id, COUNT(*) FROM producto WHERE activo = TRUE GROUP BY categoria_id";
        try (Connection conexion = ConexionBD.abrir();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet filas = sentencia.executeQuery()) {
            Map<Integer, Integer> totales = new HashMap<>();
            while (filas.next()) {
                totales.put(filas.getInt(1), filas.getInt(2));
            }
            return totales;
        } catch (SQLException error) {
            throw new AccesoDatosException("No se han podido contar los productos de cada categoría", error);
        }
    }

    // El id lo pone la base (IDENTITY) y activo queda en TRUE, que es su valor por defecto.
    @Override
    public void crear(String nombre, String descripcion) {
        actualizar("INSERT INTO categoria (nombre, descripcion) VALUES (?, ?)", nombre, descripcion);
    }

    @Override
    public boolean modificar(int id, String nombre, String descripcion) {
        return actualizar("UPDATE categoria SET nombre = ?, descripcion = ? WHERE id = ?", nombre, descripcion, id) == 1;
    }

    @Override
    public boolean cambiarActivo(int id, boolean activo) {
        return actualizar("UPDATE categoria SET activo = ? WHERE id = ?", activo, id) == 1;
    }

    // «Object...» permite pasar tantos valores como «?» tenga la consulta.
    private static List<Categoria> consultar(String sql, Object... valores) {
        try (Connection conexion = ConexionBD.abrir();
                PreparedStatement sentencia = preparar(conexion, sql, valores);
                ResultSet filas = sentencia.executeQuery()) {
            List<Categoria> categorias = new ArrayList<>();
            while (filas.next()) {
                categorias.add(new Categoria(
                        filas.getInt("id"),
                        filas.getString("nombre"),
                        filas.getString("descripcion"),
                        filas.getBoolean("activo")));
            }
            return categorias;
        } catch (SQLException error) {
            throw new AccesoDatosException("No se han podido leer las categorías", error);
        }
    }

    /** Ejecuta un INSERT o un UPDATE y devuelve cuántas filas ha cambiado. */
    private static int actualizar(String sql, Object... valores) {
        try (Connection conexion = ConexionBD.abrir();
                PreparedStatement sentencia = preparar(conexion, sql, valores)) {
            return sentencia.executeUpdate();
        } catch (SQLException error) {
            throw new AccesoDatosException("No se ha podido guardar la categoría", error);
        }
    }

    private static PreparedStatement preparar(Connection conexion, String sql, Object... valores)
            throws SQLException {
        PreparedStatement sentencia = conexion.prepareStatement(sql);
        for (int i = 0; i < valores.length; i++) {
            sentencia.setObject(i + 1, valores[i]);
        }
        return sentencia;
    }
}

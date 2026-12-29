package es.uah.oleum.dao;

import es.uah.oleum.config.ConexionBD;
import es.uah.oleum.model.CriteriosCatalogo;
import es.uah.oleum.model.OrdenCatalogo;
import es.uah.oleum.model.Producto;
import es.uah.oleum.util.Texto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Consultas de productos con JDBC. Los datos del usuario nunca se pegan al SQL: van en los «?»
 * de un PreparedStatement, así que una búsqueda con comillas o con SQL dentro es solo texto.
 */
public class ProductoDAODerby implements ProductoDAO {

    private static final String SELECT = "SELECT p.id, p.categoria_id, p.nombre, p.productor, p.origen, p.variedad, "
            + "p.formato_ml, p.precio, p.stock, p.imagen, p.activo, p.descripcion ";
    private static final String EN_VENTA = "FROM producto p JOIN categoria c ON c.id = p.categoria_id "
            + "WHERE p.activo = TRUE AND c.activo = TRUE";

    @Override
    public int contar(CriteriosCatalogo criterios) {
        List<Object> valores = new ArrayList<>();
        String sql = "SELECT COUNT(*) " + EN_VENTA + filtros(criterios, valores);
        try (Connection conexion = ConexionBD.abrir();
                PreparedStatement sentencia = preparar(conexion, sql, valores);
                ResultSet filas = sentencia.executeQuery()) {
            filas.next();
            return filas.getInt(1);
        } catch (SQLException error) {
            throw new AccesoDatosException("No se han podido contar los productos", error);
        }
    }

    @Override
    public List<Producto> buscar(CriteriosCatalogo criterios, int limite, int salto) {
        List<Object> valores = new ArrayList<>();
        // El orden de estas líneas importa: cada «?» se rellena por su posición dentro del SQL.
        String sql = SELECT + EN_VENTA + filtros(criterios, valores) + orden(criterios, valores)
                + " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        valores.add(salto);
        valores.add(limite);
        return consultar(sql, valores);
    }

    @Override
    public Optional<Producto> buscarEnVenta(int id) {
        return consultar(SELECT + EN_VENTA + " AND p.id = ?", List.of(id)).stream().findFirst();
    }

    @Override
    public List<Producto> buscarDestacados() {
        // De cada categoría, el de id más bajo que tenga existencias.
        String sql = SELECT + EN_VENTA + " AND p.id IN (SELECT MIN(d.id) FROM producto d "
                + "WHERE d.activo = TRUE AND d.stock > 0 GROUP BY d.categoria_id) ORDER BY p.categoria_id";
        return consultar(sql, List.of());
    }

    @Override
    public List<String> listarVariedades() {
        String sql = "SELECT DISTINCT p.variedad " + EN_VENTA + " ORDER BY p.variedad";
        try (Connection conexion = ConexionBD.abrir();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet filas = sentencia.executeQuery()) {
            List<String> variedades = new ArrayList<>();
            while (filas.next()) {
                variedades.add(filas.getString(1));
            }
            return variedades;
        } catch (SQLException error) {
            throw new AccesoDatosException("No se han podido leer las variedades", error);
        }
    }

    @Override
    public boolean descontarStock(Connection conexion, int productoId, int cantidad) throws SQLException {
        // Comprobar y restar en la misma sentencia evita que dos clientes se lleven la última unidad a la vez.
        String sql = "UPDATE producto SET stock = stock - ? WHERE id = ? AND stock >= ? AND activo = TRUE "
                + "AND categoria_id IN (SELECT id FROM categoria WHERE activo = TRUE)";
        try (PreparedStatement sentencia = preparar(conexion, sql, List.of(cantidad, productoId, cantidad))) {
            return sentencia.executeUpdate() == 1;
        }
    }

    // --- Construcción del SQL ---

    // Cada filtro aplicado añade su trozo de WHERE y guarda sus valores en el mismo orden que sus «?».
    private static String filtros(CriteriosCatalogo criterios, List<Object> valores) {
        StringBuilder sql = new StringBuilder();
        if (!criterios.getQ().isEmpty()) {
            sql.append(" AND p.texto_busqueda LIKE ? ESCAPE '!'");
            valores.add(contiene(criterios.getQ()));
        }
        if (!criterios.getCategorias().isEmpty()) {
            sql.append(" AND p.categoria_id IN (").append(interrogaciones(criterios.getCategorias())).append(")");
            valores.addAll(criterios.getCategorias());
        }
        if (!criterios.getVariedades().isEmpty()) {
            sql.append(" AND p.variedad IN (").append(interrogaciones(criterios.getVariedades())).append(")");
            valores.addAll(criterios.getVariedades());
        }
        if (criterios.getErrorPrecio() == null && criterios.getMin() != null) {
            sql.append(" AND p.precio >= ?");
            valores.add(criterios.getMin());
        }
        if (criterios.getErrorPrecio() == null && criterios.getMax() != null) {
            sql.append(" AND p.precio <= ?");
            valores.add(criterios.getMax());
        }
        return sql.toString();
    }

    // ORDER BY no admite «?» para elegir columna. No hay riesgo de inyección porque el texto
    // sale de este switch, nunca de la URL.
    private static String orden(CriteriosCatalogo criterios, List<Object> valores) {
        OrdenCatalogo orden = criterios.getOrden();
        return switch (orden) {
            case PRECIO_ASC -> " ORDER BY p.precio, p.nombre";
            case PRECIO_DESC -> " ORDER BY p.precio DESC, p.nombre";
            case NOMBRE -> " ORDER BY p.nombre";
            case RELEVANCIA -> ordenPorRelevancia(criterios, valores);
        };
    }

    // Primero los que tienen lo buscado en el nombre (texto_busqueda empieza por él), luego los que
    // tienen existencias y, a igualdad, por nombre.
    private static String ordenPorRelevancia(CriteriosCatalogo criterios, List<Object> valores) {
        String conExistencias = "CASE WHEN p.stock > 0 THEN 0 ELSE 1 END, p.nombre";
        if (criterios.getQ().isEmpty()) {
            return " ORDER BY " + conExistencias;
        }
        valores.add(Texto.normalizar(criterios.getQ()));
        return " ORDER BY CASE WHEN LOCATE(CAST(? AS VARCHAR(400)), SUBSTR(p.texto_busqueda, 1, LENGTH(p.nombre))) > 0 "
                + "THEN 0 ELSE 1 END, " + conExistencias;
    }

    // «%» y «_» son comodines de LIKE: con «!» delante se buscan como caracteres normales.
    private static String contiene(String busqueda) {
        String literal = Texto.normalizar(busqueda).replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + literal + "%";
    }

    // Tres valores → «?, ?, ?»
    private static String interrogaciones(List<?> valores) {
        return String.join(", ", Collections.nCopies(valores.size(), "?"));
    }

    // --- Ejecución ---

    private static PreparedStatement preparar(Connection conexion, String sql, List<?> valores) throws SQLException {
        PreparedStatement sentencia = conexion.prepareStatement(sql);
        for (int i = 0; i < valores.size(); i++) {
            sentencia.setObject(i + 1, valores.get(i));
        }
        return sentencia;
    }

    private static List<Producto> consultar(String sql, List<?> valores) {
        try (Connection conexion = ConexionBD.abrir();
                PreparedStatement sentencia = preparar(conexion, sql, valores);
                ResultSet filas = sentencia.executeQuery()) {
            List<Producto> productos = new ArrayList<>();
            while (filas.next()) {
                productos.add(leerProducto(filas));
            }
            return productos;
        } catch (SQLException error) {
            throw new AccesoDatosException("No se han podido leer los productos", error);
        }
    }

    private static Producto leerProducto(ResultSet fila) throws SQLException {
        return new Producto(
                fila.getInt("id"),
                fila.getInt("categoria_id"),
                fila.getString("nombre"),
                fila.getString("productor"),
                fila.getString("origen"),
                fila.getString("variedad"),
                fila.getInt("formato_ml"),
                fila.getBigDecimal("precio"),
                fila.getInt("stock"),
                fila.getString("imagen"),
                fila.getBoolean("activo"),
                fila.getString("descripcion"));
    }
}

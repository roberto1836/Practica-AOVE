package es.uah.oleum.dao;

import es.uah.oleum.model.CriteriosCatalogo;
import es.uah.oleum.model.Producto;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Acceso a la tabla producto. «En venta» significa activo y de una categoría activa. */
public interface ProductoDAO {

    /** Cuántos productos en venta cumplen los criterios, sin contar la paginación. */
    int contar(CriteriosCatalogo criterios);

    /** Un trozo de esos productos, ya ordenados: «limite» filas saltándose las «salto» primeras. */
    List<Producto> buscar(CriteriosCatalogo criterios, int limite, int salto);

    Optional<Producto> buscarEnVenta(int id);

    /** Un producto con existencias de cada categoría, para la portada. */
    List<Producto> buscarDestacados();

    /** Variedades que tienen algún producto en venta, por orden alfabético. */
    List<String> listarVariedades();

    /**
     * Resta existencias al confirmar un pedido. Usa la conexión que recibe, y no una propia, para formar
     * parte de la misma transacción que crea el pedido: o se guarda todo o no se guarda nada.
     *
     * @return false si ya no quedaban unidades suficientes o ya no está en venta (entonces hay que hacer rollback)
     */
    boolean descontarStock(Connection conexion, int productoId, int cantidad) throws SQLException;
}

package es.uah.oleum.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.uah.oleum.BaseDePrueba;
import es.uah.oleum.config.ConexionBD;
import es.uah.oleum.util.Texto;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

/** Comprueba que data.sql cumple lo que pide el enunciado (6.3) y que schema.sql protege los datos. */
class DatosInicialesTest {

    @BeforeAll
    static void prepararBase() {
        BaseDePrueba.preparar();
    }

    private static int numero(String sql) throws SQLException {
        try (Connection conexion = ConexionBD.abrir();
                Statement sentencia = conexion.createStatement();
                ResultSet filas = sentencia.executeQuery(sql)) {
            filas.next();
            return filas.getInt(1);
        }
    }

    private static void ejecutar(String sql) throws SQLException {
        try (Connection conexion = ConexionBD.abrir(); Statement sentencia = conexion.createStatement()) {
            sentencia.executeUpdate(sql);
        }
    }

    @Test
    void cargaMinimaDelEnunciado() throws SQLException {
        assertTrue(numero("SELECT COUNT(*) FROM categoria") >= 3);
        assertTrue(numero("SELECT COUNT(*) FROM producto") >= 12);
        assertTrue(numero("SELECT COUNT(*) FROM usuario WHERE rol = 'cliente' AND activo = TRUE") >= 2);
        assertTrue(numero("SELECT COUNT(*) FROM usuario WHERE rol = 'admin'") >= 1);
        assertEquals(5, numero("SELECT COUNT(DISTINCT estado) FROM pedido"));
    }

    @Test
    void elTotalDeCadaPedidoCuadraConSusLineas() throws SQLException {
        assertEquals(0, numero("SELECT COUNT(*) FROM pedido p WHERE p.total <> p.gastos_envio + "
                + "(SELECT SUM(l.cantidad * l.precio_unitario) FROM linea_pedido l WHERE l.pedido_id = p.id)"));
    }

    @Test
    void elTextoDeBusquedaEstaBienEscrito() throws SQLException {
        try (Connection conexion = ConexionBD.abrir();
                Statement sentencia = conexion.createStatement();
                ResultSet filas = sentencia.executeQuery(
                        "SELECT nombre, productor, origen, variedad, texto_busqueda FROM producto")) {
            while (filas.next()) {
                String esperado = Texto.normalizar(String.join(" ", filas.getString(1), filas.getString(2),
                        filas.getString(3), filas.getString(4)));
                assertEquals(esperado, filas.getString(5));
            }
        }
    }

    @Test
    void lasContrasenasDePruebaFuncionan() throws SQLException {
        try (Connection conexion = ConexionBD.abrir();
                Statement sentencia = conexion.createStatement();
                ResultSet filas = sentencia.executeQuery("SELECT rol, hash_password FROM usuario")) {
            while (filas.next()) {
                String clave = filas.getString("rol").equals("admin") ? "Admin123!" : "Cliente123!";
                assertTrue(BCrypt.checkpw(clave, filas.getString("hash_password")));
            }
        }
    }

    @Test
    void laBaseRechazaDatosImposibles() {
        assertThrows(SQLException.class, () -> ejecutar("UPDATE producto SET stock = -1 WHERE id = 1"));
        assertThrows(SQLException.class, () -> ejecutar("UPDATE pedido SET estado = 'perdido' WHERE id = 1001"));
        assertThrows(SQLException.class, () -> ejecutar("DELETE FROM producto WHERE id = 1"));
        assertThrows(SQLException.class, () -> ejecutar("INSERT INTO usuario (nombre, email, hash_password) "
                + "VALUES ('Otra Elena', 'elena@oleum.es', 'x')"));
    }
}

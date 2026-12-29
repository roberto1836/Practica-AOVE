package es.uah.oleum.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.apache.derby.tools.ij;

/**
 * Prepara la base de datos cuando Tomcat arranca la aplicación y la cierra cuando la para.
 * Si la base está vacía, ejecuta schema.sql y data.sql; si ya tiene tablas, no toca nada.
 */
@WebListener
public class InicializadorBD implements ServletContextListener {

    private static final String UTF8 = StandardCharsets.UTF_8.name();

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        crearSiEstaVacia();
    }

    // Derby embebido solo admite un «dueño» a la vez. Sin este cierre, al volver a desplegar
    // la aplicación nueva encontraría la base bloqueada por la vieja.
    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        try {
            DriverManager.getConnection("jdbc:derby:;shutdown=true");
        } catch (SQLException error) {
            // Derby avisa de que se ha cerrado bien lanzando la excepción XJ015: es lo esperado.
            if (!"XJ015".equals(error.getSQLState())) {
                evento.getServletContext().log("Derby no se ha cerrado bien", error);
            }
        }
        quitarDriver(evento);
    }

    public static void crearSiEstaVacia() {
        try (Connection conexion = ConexionBD.abrirCreando()) {
            if (!existeTabla(conexion, "PRODUCTO")) {
                // Todo o nada: si falla un script no se queda la base a medias.
                conexion.setAutoCommit(false);
                ejecutarScript(conexion, "/database/schema.sql");
                ejecutarScript(conexion, "/database/data.sql");
                conexion.commit();
            }
        } catch (SQLException | IOException error) {
            throw new IllegalStateException("No se ha podido preparar la base de datos de Oleum", error);
        }
    }

    private static boolean existeTabla(Connection conexion, String tabla) throws SQLException {
        try (ResultSet tablas = conexion.getMetaData().getTables(null, null, tabla, null)) {
            return tablas.next();
        }
    }

    private static void ejecutarScript(Connection conexion, String ruta) throws IOException, SQLException {
        try (InputStream script = InicializadorBD.class.getResourceAsStream(ruta)) {
            if (script == null) {
                throw new IOException("No se encuentra " + ruta + " dentro de la aplicación");
            }
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            // ij es la consola de Derby. runScript ejecuta el fichero y devuelve cuántas sentencias han fallado.
            int errores = ij.runScript(conexion, script, UTF8, salida, UTF8);
            if (errores > 0) {
                throw new SQLException("Han fallado " + errores + " sentencias de " + ruta + ":\n"
                        + salida.toString(StandardCharsets.UTF_8));
            }
        }
    }

    // Si el driver siguiera registrado, Tomcat no podría liberar la memoria de la aplicación parada.
    private static void quitarDriver(ServletContextEvent evento) {
        DriverManager.drivers()
                .filter(driver -> driver.getClass().getClassLoader() == InicializadorBD.class.getClassLoader())
                .forEach((Driver driver) -> {
                    try {
                        DriverManager.deregisterDriver(driver);
                    } catch (SQLException error) {
                        evento.getServletContext().log("No se ha podido quitar el driver de Derby", error);
                    }
                });
    }
}

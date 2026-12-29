package es.uah.oleum.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Único sitio que sabe dónde está la base de datos y cómo conectarse a ella.
 * Los DAO piden aquí su conexión, así que cambiar de base de datos es cambiar esta clase.
 */
public final class ConexionBD {

    /**
     * Ordena los textos como un diccionario español (la Ñ después de la N y la Á junto a la A).
     * Solo se puede elegir al crear la base.
     */
    private static final String IDIOMA = ";territory=es_ES;collation=TERRITORY_BASED";

    private static String url = "jdbc:derby:" + carpetaPorDefecto();

    static {
        try {
            // Dentro de Tomcat, el driver que viene en WEB-INF/lib no se registra solo: hay que cargarlo.
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
        } catch (ClassNotFoundException error) {
            throw new ExceptionInInitializerError(error);
        }
    }

    private ConexionBD() {
        // Solo tiene métodos estáticos.
    }

    /** Abre una conexión. Quien la pide la cierra, siempre con try-with-resources. */
    public static Connection abrir() throws SQLException {
        return DriverManager.getConnection(url);
    }

    /** Igual que abrir(), pero crea la base si todavía no existe. Solo se usa al arrancar. */
    static Connection abrirCreando() throws SQLException {
        return DriverManager.getConnection(url + ";create=true" + IDIOMA);
    }

    /** Las pruebas apuntan a una base en memoria para no tocar la de verdad. */
    public static void usarUrl(String nuevaUrl) {
        url = nuevaUrl;
    }

    // La carpeta va dentro de Tomcat y no dentro de la aplicación: así los pedidos no se borran al volver a desplegar.
    // Se puede cambiar arrancando Tomcat con -Doleum.bd=ruta
    private static String carpetaPorDefecto() {
        String elegida = System.getProperty("oleum.bd");
        if (elegida != null) {
            return elegida;
        }
        String tomcat = System.getProperty("catalina.base");
        return tomcat == null ? "oleum_bd" : tomcat + "/oleum_bd";
    }
}

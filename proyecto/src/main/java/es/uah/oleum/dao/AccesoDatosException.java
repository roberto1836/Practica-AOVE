package es.uah.oleum.dao;

/**
 * Error al hablar con la base de datos. Todos los DAO convierten aquí su SQLException, así que
 * los servicios no dependen de JDBC. Si nadie la captura, el usuario ve la página 500, sin SQL ni trazas.
 */
public class AccesoDatosException extends RuntimeException {

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

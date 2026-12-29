package es.uah.oleum;

import es.uah.oleum.config.ConexionBD;
import es.uah.oleum.config.InicializadorBD;

/** Monta la base de datos en memoria con los mismos schema.sql y data.sql que usa la aplicación. */
public final class BaseDePrueba {

    private static boolean preparada = false;

    private BaseDePrueba() {
        // Solo tiene métodos estáticos.
    }

    public static synchronized void preparar() {
        if (!preparada) {
            ConexionBD.usarUrl("jdbc:derby:memory:oleum_pruebas");
            InicializadorBD.crearSiEstaVacia();
            preparada = true;
        }
    }
}

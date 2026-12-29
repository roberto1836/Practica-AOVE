package es.uah.oleum.util;

import java.text.Normalizer;
import java.util.Locale;

/** Utilidades de texto que comparten el buscador y el alta de productos. */
public final class Texto {

    private Texto() {
        // Solo tiene métodos estáticos.
    }

    /**
     * «Jaén» → «jaen». Quita tildes y mayúsculas para comparar textos; la ñ pasa a n, así que
     * «cacerena» encuentra «Cacereña». Hace lo mismo que normalizarTexto en la Parte 1.
     */
    public static String normalizar(String texto) {
        // NFD separa cada letra de su tilde; \p{M} son esas tildes sueltas, y se borran.
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}

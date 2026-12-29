package es.uah.oleum.model;

/** Un enlace con su texto, listo para que la JSP lo pinte. */
public class Enlace {

    private final String texto;
    private final String url;

    public Enlace(String texto, String url) {
        this.texto = texto;
        this.url = url;
    }

    public String getTexto() {
        return texto;
    }

    public String getUrl() {
        return url;
    }
}

package es.uah.oleum.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Un aceite del catálogo. Equivale a una fila de la tabla producto.
 * Los get...() los usan las JSP: ${producto.nombre} llama a getNombre().
 */
public class Producto {

    private static final int ML_POR_LITRO = 1000;

    private final int id;
    private final int categoriaId;
    private final String nombre;
    private final String productor;
    private final String origen;
    private final String variedad;
    private final int formatoMl;
    private final BigDecimal precio;
    private final int stock;
    private final String imagen;
    private final boolean activo;
    private final String descripcion;

    public Producto(int id, int categoriaId, String nombre, String productor, String origen, String variedad,
            int formatoMl, BigDecimal precio, int stock, String imagen, boolean activo, String descripcion) {
        this.id = id;
        this.categoriaId = categoriaId;
        this.nombre = nombre;
        this.productor = productor;
        this.origen = origen;
        this.variedad = variedad;
        this.formatoMl = formatoMl;
        this.precio = precio;
        this.stock = stock;
        this.imagen = imagen;
        this.activo = activo;
        this.descripcion = descripcion;
    }

    public int getId() {
        return id;
    }

    public int getCategoriaId() {
        return categoriaId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getProductor() {
        return productor;
    }

    public String getOrigen() {
        return origen;
    }

    public String getVariedad() {
        return variedad;
    }

    public int getFormatoMl() {
        return formatoMl;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public int getStock() {
        return stock;
    }

    public String getImagen() {
        return imagen;
    }

    public boolean isActivo() {
        return activo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    // --- Datos calculados: no están en la tabla, salen de los anteriores ---

    public boolean isDisponible() {
        return stock > 0;
    }

    /** «500 ml» por debajo del litro; a partir de ahí, «1 L», «1,5 L» o «5 L». */
    public String getFormatoTexto() {
        if (formatoMl < ML_POR_LITRO) {
            return formatoMl + " ml";
        }
        NumberFormat numero = NumberFormat.getNumberInstance(Locale.of("es", "ES"));
        numero.setMaximumFractionDigits(1);
        return numero.format((double) formatoMl / ML_POR_LITRO) + " L";
    }

    public BigDecimal getPrecioPorLitro() {
        return precio.multiply(BigDecimal.valueOf(ML_POR_LITRO))
                .divide(BigDecimal.valueOf(formatoMl), 2, RoundingMode.HALF_UP);
    }
}

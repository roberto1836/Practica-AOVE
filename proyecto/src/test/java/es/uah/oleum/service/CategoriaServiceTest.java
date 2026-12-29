package es.uah.oleum.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.uah.oleum.BaseDePrueba;
import es.uah.oleum.config.ConexionBD;
import es.uah.oleum.dao.CategoriaDAO;
import es.uah.oleum.dao.CategoriaDAODerby;
import es.uah.oleum.dao.ProductoDAODerby;
import es.uah.oleum.model.Categoria;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Reglas de las categorías y efecto de darlas de baja. Cada prueba deja la base como estaba. */
class CategoriaServiceTest {

    private static final String DESCRIPCION = "Una descripción suficiente.";

    private final CategoriaDAO dao = new CategoriaDAODerby();
    private final CategoriaService servicio = new CategoriaService(dao);

    @BeforeAll
    static void prepararBase() {
        BaseDePrueba.preparar();
    }

    @Test
    void datosCorrectosNoDanErrores() {
        assertEquals(Map.of(), servicio.validar(null, "Edición limitada", DESCRIPCION));
    }

    @Test
    void camposVaciosOLargosDanUnMensajeCadaUno() {
        assertEquals(List.of("nombre", "descripcion"), List.copyOf(servicio.validar(null, "", "").keySet()));
        assertTrue(servicio.validar(null, "a".repeat(61), DESCRIPCION).containsKey("nombre"));
        assertTrue(servicio.validar(null, "Edición limitada", "a".repeat(301)).containsKey("descripcion"));
    }

    @Test
    void elNombreRepetidoSeDetectaSinTildesNiMayusculas() {
        assertEquals("Ya existe una categoría con ese nombre.",
                servicio.validar(null, "ECOLOGICO", DESCRIPCION).get("nombre"));
    }

    @Test
    void alEditarSePuedeDejarElMismoNombre() {
        assertEquals(Map.of(), servicio.validar(2, "Ecológico", DESCRIPCION));
        assertTrue(servicio.validar(1, "Ecológico", DESCRIPCION).containsKey("nombre"));
    }

    @Test
    void crearModificarYDarDeBaja() throws SQLException {
        servicio.crear("Categoría de prueba", DESCRIPCION);
        Categoria creada = servicio.listarTodas().stream()
                .filter(categoria -> categoria.getNombre().equals("Categoría de prueba")).findFirst().orElseThrow();
        try {
            assertTrue(creada.isActivo());
            assertTrue(servicio.modificar(creada.getId(), "Otro nombre", DESCRIPCION));
            assertTrue(servicio.cambiarActivo(creada.getId(), false));
            Categoria despues = servicio.buscar(creada.getId()).orElseThrow();
            assertEquals("Otro nombre", despues.getNombre());
            assertFalse(despues.isActivo());
            assertTrue(dao.listarActivas().stream().noneMatch(categoria -> categoria.getId() == creada.getId()));
        } finally {
            try (Connection conexion = ConexionBD.abrir(); var sentencia = conexion.createStatement()) {
                sentencia.executeUpdate("DELETE FROM categoria WHERE id = " + creada.getId());
            }
        }
    }

    @Test
    void conLaCategoriaDeBajaSusProductosNiSeVenNiSeVenden() throws SQLException {
        ProductoDAODerby productos = new ProductoDAODerby();
        servicio.cambiarActivo(1, false);
        try (Connection conexion = ConexionBD.abrir()) {
            assertTrue(productos.buscarEnVenta(1).isEmpty());
            // Aunque alguien lo tuviera ya en el carrito.
            assertFalse(productos.descontarStock(conexion, 1, 1));
        } finally {
            servicio.cambiarActivo(1, true);
        }
        assertTrue(productos.buscarEnVenta(1).isPresent());
    }

    @Test
    void unaCategoriaQueNoExisteNoSeModifica() {
        assertFalse(servicio.modificar(999, "Nada", DESCRIPCION));
        assertFalse(servicio.cambiarActivo(999, false));
    }
}

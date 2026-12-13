package com.cuevadeltintal.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cuevadeltintal.modelo.Categoria;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Pruebas de las validaciones de los formularios (textos, numeros, caracteres
 * especiales y longitudes) declaradas con Bean Validation.
 *
 * <p>Corresponden a los casos documentados en la evidencia AA3-EV02.</p>
 */
class ValidacionFormularioTest {

    private static ValidatorFactory fabrica;
    private static Validator validador;

    /** Crea el validador de Bean Validation una sola vez. */
    @BeforeAll
    static void crearValidador() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    /** Libera los recursos del validador. */
    @AfterAll
    static void cerrarValidador() {
        fabrica.close();
    }

    /**
     * Construye un formulario de producto con datos correctos.
     *
     * @return formulario valido que cada prueba modifica
     */
    private ProductoFormulario formularioValido() {
        ProductoFormulario formulario = new ProductoFormulario();
        formulario.setIdCategoria(1);
        formulario.setNombre("Aguardiente Antioqueño 750 ml");
        formulario.setDescripcion("Sin azucar, botella de vidrio");
        formulario.setPrecioVenta(new BigDecimal("58000.50"));
        formulario.setCantidadDisponible(24);
        formulario.setStockMinimo(6);
        return formulario;
    }

    /**
     * Devuelve los nombres de los campos que tienen errores de validacion.
     *
     * @param objeto formulario o entidad que se valida
     * @return conjunto de campos con error
     */
    private Set<String> camposConError(Object objeto) {
        Set<ConstraintViolation<Object>> errores = validador.validate(objeto);
        return errores.stream()
                .map(error -> error.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    void formularioCorrectoNoTieneErrores() {
        assertTrue(camposConError(formularioValido()).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "Ro"})
    void nombreVacioOMuyCortoEsRechazado(String nombre) {
        ProductoFormulario formulario = formularioValido();
        formulario.setNombre(nombre);
        assertTrue(camposConError(formulario).contains("nombre"));
    }

    @Test
    void nombreDeMasDeCienCaracteresEsRechazado() {
        ProductoFormulario formulario = formularioValido();
        formulario.setNombre("A".repeat(101));
        assertEquals(Set.of("nombre"), camposConError(formulario));
    }

    @ParameterizedTest
    @ValueSource(strings = {"<script>alert(1)</script>", "Ron $$$", "Cerveza#1", "Vino @casa"})
    void nombreConCaracteresEspecialesEsRechazado(String nombre) {
        ProductoFormulario formulario = formularioValido();
        formulario.setNombre(nombre);
        assertEquals(Set.of("nombre"), camposConError(formulario));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Ron Viejo de Caldas 8 años", "Whisky Old Parr (12 años)", "Club Colombia - Roja 330 ml"})
    void nombreConTildesYSignosPermitidosEsAceptado(String nombre) {
        ProductoFormulario formulario = formularioValido();
        formulario.setNombre(nombre);
        assertTrue(camposConError(formulario).isEmpty());
    }

    @Test
    void descripcionConEtiquetasHtmlEsRechazada() {
        ProductoFormulario formulario = formularioValido();
        formulario.setDescripcion("<b>Oferta</b>");
        assertEquals(Set.of("descripcion"), camposConError(formulario));
    }

    @Test
    void descripcionDeMasDe255CaracteresEsRechazada() {
        ProductoFormulario formulario = formularioValido();
        formulario.setDescripcion("x".repeat(256));
        assertEquals(Set.of("descripcion"), camposConError(formulario));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-100", "0", "4500.555", "123456789"})
    void precioNegativoCeroOFueraDeRangoEsRechazado(String precio) {
        ProductoFormulario formulario = formularioValido();
        formulario.setPrecioVenta(new BigDecimal(precio));
        assertEquals(Set.of("precioVenta"), camposConError(formulario));
    }

    @Test
    void cantidadNegativaOMayorAlLimiteEsRechazada() {
        ProductoFormulario formulario = formularioValido();
        formulario.setCantidadDisponible(-1);
        assertEquals(Set.of("cantidadDisponible"), camposConError(formulario));
        formulario.setCantidadDisponible(100000);
        assertEquals(Set.of("cantidadDisponible"), camposConError(formulario));
    }

    @Test
    void stockMinimoMayorA9999EsRechazado() {
        ProductoFormulario formulario = formularioValido();
        formulario.setStockMinimo(10000);
        assertEquals(Set.of("stockMinimo"), camposConError(formulario));
    }

    @Test
    void camposObligatoriosVaciosSonRechazados() {
        ProductoFormulario formulario = new ProductoFormulario();
        assertEquals(Set.of("idCategoria", "nombre", "precioVenta", "cantidadDisponible", "stockMinimo"),
                camposConError(formulario));
    }

    @Test
    void categoriaConCaracteresEspecialesEsRechazada() {
        Categoria categoria = new Categoria("Vinos <tintos>", "Vinos importados");
        assertEquals(Set.of("nombre"), camposConError(categoria));
    }

    @Test
    void categoriaCorrectaEsAceptada() {
        Categoria categoria = new Categoria("Vinos y espumosos", "Vinos nacionales e importados");
        assertTrue(camposConError(categoria).isEmpty());
    }
}

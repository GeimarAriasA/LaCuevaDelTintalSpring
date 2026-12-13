package com.cuevadeltintal.modelo;

import com.cuevadeltintal.dto.ProductoFormulario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Entidad JPA que representa una categoria de productos del bar
 * (por ejemplo: Cervezas, Licores, Gaseosas).
 *
 * <p>Se mapea a la tabla {@code categoria}. Relacion: una categoria agrupa
 * muchos productos (1:N).</p>
 */
@Entity
@Table(name = "categoria")
public class Categoria {

    /** Identificador autoincremental de la categoria. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Integer idCategoria;

    /** Nombre unico de la categoria. */
    @NotBlank(message = "El nombre de la categoria es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Pattern(regexp = ProductoFormulario.PATRON_NOMBRE,
            message = "El nombre solo admite letras, numeros, espacios y los signos . , - ' & ( ) / %")
    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;

    /** Descripcion opcional de la categoria. */
    @Size(max = 255, message = "La descripcion no puede superar 255 caracteres")
    @Pattern(regexp = ProductoFormulario.PATRON_TEXTO_LIBRE,
            message = "La descripcion no admite los caracteres < > { } $ # @ *")
    @Column(name = "descripcion", length = 255)
    private String descripcion;

    /** Constructor vacio requerido por JPA. */
    public Categoria() {
    }

    /**
     * Crea una categoria con sus datos basicos.
     *
     * @param nombre      nombre de la categoria
     * @param descripcion descripcion de la categoria
     */
    public Categoria(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public Integer getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Integer idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}

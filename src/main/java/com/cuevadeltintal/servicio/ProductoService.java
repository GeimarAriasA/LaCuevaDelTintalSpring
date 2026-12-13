package com.cuevadeltintal.servicio;

import com.cuevadeltintal.dto.ProductoFormulario;
import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Inventario;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.repositorio.ProductoRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio con la logica de negocio del modulo de productos e inventario.
 *
 * <p>Implementa las historias de usuario de registrar, consultar, actualizar y
 * eliminar productos. Gracias a {@link Transactional}, el producto y su inventario
 * se guardan en la misma transaccion: si algo falla, no queda nada a medias.</p>
 */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;

    /**
     * @param productoRepository repositorio de productos
     * @param categoriaService   servicio de categorias, para validar la categoria elegida
     */
    public ProductoService(ProductoRepository productoRepository, CategoriaService categoriaService) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
    }

    /**
     * Lista los productos o los filtra por nombre o categoria si se envia un texto de busqueda.
     *
     * @param textoBusqueda texto a buscar; puede ser nulo o vacio
     * @return productos encontrados
     */
    @Transactional(readOnly = true)
    public List<Producto> listarProductos(String textoBusqueda) {
        if (textoBusqueda == null || textoBusqueda.isBlank()) {
            return productoRepository.listarConDetalle();
        }
        return productoRepository.buscarPorNombre(textoBusqueda.trim());
    }

    /**
     * Consulta un producto por su codigo.
     *
     * @param idProducto codigo del producto
     * @return producto con categoria e inventario
     * @throws RecursoNoEncontradoException si no existe
     */
    @Transactional(readOnly = true)
    public Producto buscarProducto(Integer idProducto) {
        return productoRepository.buscarConDetalle(idProducto)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el producto con codigo " + idProducto));
    }

    /**
     * Inserta un producto nuevo o actualiza uno existente junto con su inventario.
     *
     * @param formulario datos validados del formulario
     * @return producto guardado
     */
    @Transactional
    public Producto guardarProducto(ProductoFormulario formulario) {
        if (formulario.getStockMinimo() > 9999) {
            throw new ReglaNegocioException("El stock minimo no puede superar 9999 unidades");
        }
        String nombre = formulario.getNombre().trim();
        boolean nombreRepetido = formulario.esEdicion()
                ? productoRepository.existsByNombreIgnoreCaseAndIdProductoNot(nombre, formulario.getIdProducto())
                : productoRepository.existsByNombreIgnoreCase(nombre);
        if (nombreRepetido) {
            throw new ReglaNegocioException("Ya existe un producto con el nombre " + nombre);
        }
        Producto producto = formulario.esEdicion()
                ? buscarProducto(formulario.getIdProducto())
                : new Producto();

        producto.setCategoria(categoriaService.buscarCategoria(formulario.getIdCategoria()));
        producto.setNombre(nombre);
        producto.setDescripcion(formulario.getDescripcion());
        producto.setPrecioVenta(formulario.getPrecioVenta());
        producto.setEstado(formulario.isEstado());

        Inventario inventario = producto.getInventario() != null
                ? producto.getInventario()
                : new Inventario();
        inventario.setCantidadDisponible(formulario.getCantidadDisponible());
        inventario.setStockMinimo(formulario.getStockMinimo());
        producto.asignarInventario(inventario);

        return productoRepository.save(producto);
    }

    /**
     * Elimina un producto; su inventario se borra en cascada.
     *
     * @param idProducto codigo del producto
     */
    @Transactional
    public void eliminarProducto(Integer idProducto) {
        productoRepository.delete(buscarProducto(idProducto));
    }
}

package com.cuevadeltintal.servicio;

import com.cuevadeltintal.dto.MovimientoFormulario;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Inventario;
import com.cuevadeltintal.modelo.MovimientoInventario;
import com.cuevadeltintal.modelo.MovimientoInventario.TipoMovimiento;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.repositorio.MovimientoInventarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de negocio de las entradas y salidas de inventario (HU-006).
 */
@Service
public class MovimientoInventarioService {

    /** Maximo de unidades que puede tener un producto en inventario. */
    public static final int EXISTENCIA_MAXIMA = 99999;

    private final MovimientoInventarioRepository movimientoRepository;
    private final ProductoService productoService;

    public MovimientoInventarioService(MovimientoInventarioRepository movimientoRepository,
            ProductoService productoService) {
        this.movimientoRepository = movimientoRepository;
        this.productoService = productoService;
    }

    /**
     * Consulta el historial de movimientos de un producto.
     *
     * @param idProducto codigo del producto
     * @return movimientos del mas reciente al mas antiguo
     */
    @Transactional(readOnly = true)
    public List<MovimientoInventario> listarMovimientos(Integer idProducto) {
        return movimientoRepository.findByProductoIdProductoOrderByIdMovimientoDesc(idProducto);
    }

    /**
     * Registra una entrada o salida, actualiza las existencias y guarda el movimiento
     * en una misma transaccion.
     *
     * @param idProducto codigo del producto
     * @param formulario datos del movimiento
     * @return movimiento guardado
     * @throws ReglaNegocioException si la salida supera las existencias o la entrada el maximo
     */
    @Transactional
    public MovimientoInventario registrarMovimiento(Integer idProducto, MovimientoFormulario formulario) {
        Producto producto = productoService.buscarProducto(idProducto);
        String observacion = formulario.getObservacion() == null ? null : formulario.getObservacion().trim();
        return registrar(producto, formulario.getTipo(), formulario.getCantidad(), observacion);
    }

    /**
     * Aplica una entrada o salida a las existencias de un producto y guarda el movimiento.
     * Tambien la usan las compras (entradas) y las ventas (salidas).
     *
     * @param producto    producto con su inventario cargado
     * @param tipo        entrada o salida
     * @param cantidad    unidades que entran o salen
     * @param observacion detalle opcional, por ejemplo "Venta #3"
     * @return movimiento guardado
     * @throws ReglaNegocioException si la salida supera las existencias o la entrada el maximo
     */
    @Transactional
    public MovimientoInventario registrar(Producto producto, TipoMovimiento tipo, int cantidad,
            String observacion) {
        Inventario inventario = producto.getInventario();
        int disponible = inventario.getCantidadDisponible();

        int resultante;
        if (tipo == TipoMovimiento.SALIDA) {
            if (cantidad > disponible) {
                throw new ReglaNegocioException("No hay existencias suficientes de " + producto.getNombre()
                        + ": solo hay " + disponible + " unidades disponibles");
            }
            resultante = disponible - cantidad;
        } else {
            resultante = disponible + cantidad;
            if (resultante > EXISTENCIA_MAXIMA) {
                throw new ReglaNegocioException("Las existencias no pueden superar "
                        + EXISTENCIA_MAXIMA + " unidades");
            }
        }

        inventario.setCantidadDisponible(resultante);
        return movimientoRepository.save(new MovimientoInventario(
                producto, tipo, cantidad, resultante, observacion));
    }
}

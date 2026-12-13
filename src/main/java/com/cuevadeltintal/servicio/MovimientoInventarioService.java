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
        Inventario inventario = producto.getInventario();
        int disponible = inventario.getCantidadDisponible();
        int cantidad = formulario.getCantidad();

        int resultante;
        if (formulario.getTipo() == TipoMovimiento.SALIDA) {
            if (cantidad > disponible) {
                throw new ReglaNegocioException("No hay existencias suficientes: solo hay "
                        + disponible + " unidades disponibles");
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
        String observacion = formulario.getObservacion() == null ? null : formulario.getObservacion().trim();
        return movimientoRepository.save(new MovimientoInventario(
                producto, formulario.getTipo(), cantidad, resultante, observacion));
    }
}

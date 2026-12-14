package com.cuevadeltintal.servicio;

import com.cuevadeltintal.dto.ItemSolicitud;
import com.cuevadeltintal.dto.VentaSolicitud;
import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.DetalleVenta;
import com.cuevadeltintal.modelo.MovimientoInventario.TipoMovimiento;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.modelo.Venta;
import com.cuevadeltintal.repositorio.VentaRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de negocio de las ventas (HU-010 a HU-012).
 */
@Service
public class VentaService {

    private final VentaRepository ventaRepository;
    private final ClienteService clienteService;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final MovimientoInventarioService movimientoService;

    public VentaService(VentaRepository ventaRepository, ClienteService clienteService,
            UsuarioService usuarioService, ProductoService productoService,
            MovimientoInventarioService movimientoService) {
        this.ventaRepository = ventaRepository;
        this.clienteService = clienteService;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
        this.movimientoService = movimientoService;
    }

    /**
     * Registra una venta en una sola transaccion (HU-010): agrupa cantidades del mismo
     * producto, valida que este activo (HU-004) y con existencias, calcula subtotales y
     * total con el precio actual, guarda la venta y descuenta el inventario.
     *
     * @param solicitud cliente opcional, vendedor y productos
     * @return venta guardada con sus detalles
     */
    @Transactional
    public Venta registrar(VentaSolicitud solicitud) {
        Venta venta = new Venta();
        venta.setUsuario(usuarioService.buscarActivo(solicitud.idUsuario()));
        if (solicitud.idCliente() != null) {
            venta.setCliente(clienteService.buscar(solicitud.idCliente()));
        }

        Map<Integer, Integer> cantidades = new LinkedHashMap<>();
        for (ItemSolicitud item : solicitud.productos()) {
            cantidades.merge(item.idProducto(), item.cantidad(), Integer::sum);
        }

        for (Map.Entry<Integer, Integer> entrada : cantidades.entrySet()) {
            Producto producto = productoService.buscarProducto(entrada.getKey());
            int cantidad = entrada.getValue();
            if (!producto.isEstado()) {
                throw new ReglaNegocioException("El producto " + producto.getNombre()
                        + " esta inactivo y no se puede vender");
            }
            int disponible = producto.getInventario().getCantidadDisponible();
            if (cantidad > disponible) {
                throw new ReglaNegocioException("No hay existencias suficientes de " + producto.getNombre()
                        + ": solo hay " + disponible + " unidades disponibles");
            }
            venta.agregarDetalle(new DetalleVenta(producto, cantidad));
        }

        Venta guardada = ventaRepository.save(venta);
        for (DetalleVenta detalle : guardada.getDetalles()) {
            movimientoService.registrar(detalle.getProducto(), TipoMovimiento.SALIDA,
                    detalle.getCantidad(), "Venta #" + guardada.getIdVenta());
        }
        return guardada;
    }

    /**
     * Consulta las ventas en un rango de fechas opcional (HU-011).
     *
     * @param desde fecha inicial
     * @param hasta fecha final (incluida)
     * @return ventas con sus detalles
     */
    @Transactional(readOnly = true)
    public List<Venta> listar(LocalDate desde, LocalDate hasta) {
        RangoFechas rango = RangoFechas.de(desde, hasta);
        return ventaRepository.buscar(rango.inicio(), rango.fin());
    }

    /**
     * Consulta el detalle de una venta (HU-012).
     *
     * @param idVenta codigo de la venta
     * @return venta con sus productos, cantidades y precios
     */
    @Transactional(readOnly = true)
    public Venta buscar(Integer idVenta) {
        return ventaRepository.findWithDetallesByIdVenta(idVenta)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la venta con codigo " + idVenta));
    }
}

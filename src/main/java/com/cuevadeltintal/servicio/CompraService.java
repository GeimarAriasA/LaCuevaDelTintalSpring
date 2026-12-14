package com.cuevadeltintal.servicio;

import com.cuevadeltintal.dto.CompraSolicitud;
import com.cuevadeltintal.dto.ItemSolicitud;
import com.cuevadeltintal.excepcion.DatosInvalidosException;
import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.modelo.Compra;
import com.cuevadeltintal.modelo.DetalleCompra;
import com.cuevadeltintal.modelo.MovimientoInventario.TipoMovimiento;
import com.cuevadeltintal.repositorio.CompraRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de negocio de las compras a proveedores (HU-008 y HU-009).
 */
@Service
public class CompraService {

    private final CompraRepository compraRepository;
    private final ProveedorService proveedorService;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;
    private final MovimientoInventarioService movimientoService;

    public CompraService(CompraRepository compraRepository, ProveedorService proveedorService,
            UsuarioService usuarioService, ProductoService productoService,
            MovimientoInventarioService movimientoService) {
        this.compraRepository = compraRepository;
        this.proveedorService = proveedorService;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
        this.movimientoService = movimientoService;
    }

    /**
     * Registra una compra, calcula su total y suma las unidades al inventario
     * (HU-008, criterios 1 a 4). Todo ocurre en una sola transaccion: si algo falla
     * no se guarda nada.
     *
     * @param solicitud proveedor, usuario y productos comprados
     * @return compra guardada con sus detalles
     */
    @Transactional
    public Compra registrar(CompraSolicitud solicitud) {
        Compra compra = new Compra();
        compra.setProveedor(proveedorService.buscar(solicitud.idProveedor()));
        compra.setUsuario(usuarioService.buscarActivo(solicitud.idUsuario()));
        for (ItemSolicitud item : solicitud.productos()) {
            if (item.precioUnitario() == null) {
                throw new DatosInvalidosException("El precio unitario es obligatorio en las compras");
            }
            compra.agregarDetalle(new DetalleCompra(
                    productoService.buscarProducto(item.idProducto()), item.cantidad(), item.precioUnitario()));
        }
        Compra guardada = compraRepository.save(compra);
        for (DetalleCompra detalle : guardada.getDetalles()) {
            movimientoService.registrar(detalle.getProducto(), TipoMovimiento.ENTRADA, detalle.getCantidad(),
                    "Compra #" + guardada.getIdCompra());
        }
        return guardada;
    }

    /**
     * Consulta las compras por fecha y proveedor (HU-009). Los filtros son opcionales.
     *
     * @param desde       fecha inicial
     * @param hasta       fecha final (incluida)
     * @param idProveedor proveedor
     * @return compras con sus detalles
     */
    @Transactional(readOnly = true)
    public List<Compra> listar(LocalDate desde, LocalDate hasta, Integer idProveedor) {
        RangoFechas rango = RangoFechas.de(desde, hasta);
        return compraRepository.buscar(rango.inicio(), rango.fin(), idProveedor);
    }

    /**
     * @param idCompra codigo de la compra
     * @return compra con sus detalles
     */
    @Transactional(readOnly = true)
    public Compra buscar(Integer idCompra) {
        return compraRepository.findWithDetallesByIdCompra(idCompra)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la compra con codigo " + idCompra));
    }
}

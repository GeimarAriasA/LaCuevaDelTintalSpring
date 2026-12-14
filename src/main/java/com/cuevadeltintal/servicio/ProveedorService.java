package com.cuevadeltintal.servicio;

import com.cuevadeltintal.dto.ProveedorSolicitud;
import com.cuevadeltintal.excepcion.RecursoNoEncontradoException;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Proveedor;
import com.cuevadeltintal.repositorio.CompraRepository;
import com.cuevadeltintal.repositorio.ProveedorRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Logica de negocio de los proveedores (HU-014).
 */
@Service
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;
    private final CompraRepository compraRepository;

    public ProveedorService(ProveedorRepository proveedorRepository, CompraRepository compraRepository) {
        this.proveedorRepository = proveedorRepository;
        this.compraRepository = compraRepository;
    }

    /** @return proveedores ordenados por nombre */
    @Transactional(readOnly = true)
    public List<Proveedor> listar() {
        return proveedorRepository.findAllByOrderByNombreAsc();
    }

    /**
     * @param idProveedor codigo del proveedor
     * @return proveedor encontrado
     * @throws RecursoNoEncontradoException si no existe
     */
    @Transactional(readOnly = true)
    public Proveedor buscar(Integer idProveedor) {
        return proveedorRepository.findById(idProveedor)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el proveedor con codigo " + idProveedor));
    }

    /**
     * Registra un proveedor nuevo.
     *
     * @param solicitud datos validados
     * @return proveedor guardado
     * @throws ReglaNegocioException si la identificacion ya esta registrada
     */
    @Transactional
    public Proveedor crear(ProveedorSolicitud solicitud) {
        if (proveedorRepository.existsByIdentificacion(solicitud.identificacion().trim())) {
            throw new ReglaNegocioException("Ya existe un proveedor con la identificacion " + solicitud.identificacion());
        }
        return proveedorRepository.save(copiarDatos(new Proveedor(), solicitud));
    }

    /**
     * Actualiza los datos de un proveedor (HU-014, criterio 3). Sus compras anteriores se conservan.
     *
     * @param idProveedor codigo del proveedor
     * @param solicitud   datos validados
     * @return proveedor actualizado
     */
    @Transactional
    public Proveedor actualizar(Integer idProveedor, ProveedorSolicitud solicitud) {
        Proveedor proveedor = buscar(idProveedor);
        if (proveedorRepository.existsByIdentificacionAndIdProveedorNot(solicitud.identificacion().trim(), idProveedor)) {
            throw new ReglaNegocioException("Ya existe otro proveedor con la identificacion " + solicitud.identificacion());
        }
        return proveedorRepository.save(copiarDatos(proveedor, solicitud));
    }

    /**
     * Elimina un proveedor que no tenga compras (HU-014, criterio 4: conservar el historial).
     *
     * @param idProveedor codigo del proveedor
     * @throws ReglaNegocioException si el proveedor tiene compras registradas
     */
    @Transactional
    public void eliminar(Integer idProveedor) {
        Proveedor proveedor = buscar(idProveedor);
        if (compraRepository.existsByProveedorIdProveedor(idProveedor)) {
            throw new ReglaNegocioException("No se puede eliminar el proveedor porque tiene compras registradas");
        }
        proveedorRepository.delete(proveedor);
    }

    /** Copia los datos de la solicitud quitando espacios sobrantes y guardando nulos en los campos vacios. */
    private Proveedor copiarDatos(Proveedor proveedor, ProveedorSolicitud solicitud) {
        proveedor.setNombre(solicitud.nombre().trim());
        proveedor.setIdentificacion(solicitud.identificacion().trim());
        proveedor.setTelefono(Textos.limpiar(solicitud.telefono()));
        proveedor.setCorreo(Textos.limpiar(solicitud.correo()));
        proveedor.setDireccion(Textos.limpiar(solicitud.direccion()));
        return proveedor;
    }
}

package com.cuevadeltintal.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cuevadeltintal.dto.ProveedorSolicitud;
import com.cuevadeltintal.excepcion.ReglaNegocioException;
import com.cuevadeltintal.modelo.Proveedor;
import com.cuevadeltintal.repositorio.CompraRepository;
import com.cuevadeltintal.repositorio.ProveedorRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Pruebas del modulo de proveedores (HU-014).
 */
@ExtendWith(MockitoExtension.class)
class ProveedorServiceTest {

    @Mock
    private ProveedorRepository proveedorRepository;
    @Mock
    private CompraRepository compraRepository;

    private ProveedorService proveedorService;

    @BeforeEach
    void prepararServicio() {
        proveedorService = new ProveedorService(proveedorRepository, compraRepository);
    }

    @Test
    void actualizarCambiaLosDatosDelProveedor() {
        Proveedor proveedor = new Proveedor();
        when(proveedorRepository.findById(1)).thenReturn(Optional.of(proveedor));
        when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(i -> i.getArgument(0));

        Proveedor actualizado = proveedorService.actualizar(1,
                new ProveedorSolicitud("Licores del Sur SAS", " 900404040-1 ", "3001234567", null, "Calle 10"));

        assertEquals("900404040-1", actualizado.getIdentificacion());
        assertEquals("Calle 10", actualizado.getDireccion());
    }

    @Test
    void noPermiteNitDeOtroProveedor() {
        when(proveedorRepository.findById(1)).thenReturn(Optional.of(new Proveedor()));
        when(proveedorRepository.existsByIdentificacionAndIdProveedorNot("900404040", 1)).thenReturn(true);

        assertThrows(ReglaNegocioException.class, () -> proveedorService.actualizar(1,
                new ProveedorSolicitud("Licores del Sur", "900404040", null, null, null)));
        verify(proveedorRepository, never()).save(any());
    }

    @Test
    void noEliminaProveedorConCompras() {
        when(proveedorRepository.findById(2)).thenReturn(Optional.of(new Proveedor()));
        when(compraRepository.existsByProveedorIdProveedor(2)).thenReturn(true);

        assertThrows(ReglaNegocioException.class, () -> proveedorService.eliminar(2));
        verify(proveedorRepository, never()).delete(any());
    }
}

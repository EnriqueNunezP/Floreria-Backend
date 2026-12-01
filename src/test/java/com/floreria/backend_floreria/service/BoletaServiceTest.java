package com.floreria.backend_floreria.service;

import com.floreria.backend_floreria.dto.BoletaRequest;
import com.floreria.backend_floreria.exception.ReglaNegocioException;
import com.floreria.backend_floreria.model.Boleta;
import com.floreria.backend_floreria.model.Producto;
import com.floreria.backend_floreria.model.Usuario;
import com.floreria.backend_floreria.repository.BoletaRepository;
import com.floreria.backend_floreria.repository.ProductoRepository;
import com.floreria.backend_floreria.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de la lógica de negocio de compras (sin base de datos:
 * los repositorios se simulan con Mockito).
 */
@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock private BoletaRepository boletaRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private UsuarioRepository usuarioRepository;

    @InjectMocks private BoletaService boletaService;

    private Usuario cliente;
    private Producto rosas;

    @BeforeEach
    void setUp() {
        cliente = new Usuario();
        cliente.setId(1L);
        cliente.setEmail("cliente@floreria.cl");
        cliente.setRol("CLIENTE");

        rosas = new Producto();
        rosas.setId(10L);
        rosas.setNombre("Ramo de Rosas");
        rosas.setPrecio(15000);
        rosas.setStock(5);
    }

    @Test
    void crearBoleta_calculaTotalConPrecioDeLaBD_yDescuentaStock() {
        when(usuarioRepository.findByEmail("cliente@floreria.cl")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(rosas));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaRequest request = new BoletaRequest(List.of(new BoletaRequest.Item(10L, 2)));
        Boleta boleta = boletaService.crear(request, "cliente@floreria.cl");

        assertThat(boleta.getTotal()).isEqualTo(30000);
        assertThat(boleta.getUsuario()).isEqualTo(cliente);
        assertThat(boleta.getDetalles()).hasSize(1);
        assertThat(boleta.getDetalles().get(0).getPrecioUnitario()).isEqualTo(15000);
        assertThat(boleta.getDetalles().get(0).getSubtotal()).isEqualTo(30000);
        assertThat(rosas.getStock()).isEqualTo(3);
    }

    @Test
    void crearBoleta_agrupaItemsRepetidosDelMismoProducto() {
        when(usuarioRepository.findByEmail("cliente@floreria.cl")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(rosas));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaRequest request = new BoletaRequest(List.of(
                new BoletaRequest.Item(10L, 1),
                new BoletaRequest.Item(10L, 2)));
        Boleta boleta = boletaService.crear(request, "cliente@floreria.cl");

        assertThat(boleta.getDetalles()).hasSize(1);
        assertThat(boleta.getDetalles().get(0).getCantidad()).isEqualTo(3);
        assertThat(boleta.getTotal()).isEqualTo(45000);
    }

    @Test
    void crearBoleta_conStockInsuficiente_lanzaErrorYNoGuarda() {
        when(usuarioRepository.findByEmail("cliente@floreria.cl")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(rosas));

        BoletaRequest request = new BoletaRequest(List.of(new BoletaRequest.Item(10L, 99)));

        assertThatThrownBy(() -> boletaService.crear(request, "cliente@floreria.cl"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("Stock insuficiente");
        verify(boletaRepository, never()).save(any());
        assertThat(rosas.getStock()).isEqualTo(5);
    }

    @Test
    void crearBoleta_conProductoInexistente_lanzaError() {
        when(usuarioRepository.findByEmail("cliente@floreria.cl")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        BoletaRequest request = new BoletaRequest(List.of(new BoletaRequest.Item(99L, 1)));

        assertThatThrownBy(() -> boletaService.crear(request, "cliente@floreria.cl"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("no existe");
    }

    @Test
    void anularBoleta_devuelveElStock() {
        when(usuarioRepository.findByEmail("cliente@floreria.cl")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(rosas));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        Boleta boleta = boletaService.crear(
                new BoletaRequest(List.of(new BoletaRequest.Item(10L, 2))), "cliente@floreria.cl");
        boleta.setId(1L);
        when(boletaRepository.findById(1L)).thenReturn(Optional.of(boleta));

        Boleta anulada = boletaService.cambiarEstado(1L, Boleta.ESTADO_ANULADA);

        assertThat(anulada.getEstado()).isEqualTo(Boleta.ESTADO_ANULADA);
        assertThat(rosas.getStock()).isEqualTo(5);
    }
}

package com.oriontek.clientes.cqrs.queryhandlers;

import com.oriontek.clientes.cqrs.queries.ListarDireccionesPorClienteQuery;
import com.oriontek.clientes.cqrs.queries.ObtenerDireccionPorIdQuery;
import com.oriontek.clientes.domain.Cliente;
import com.oriontek.clientes.domain.Direccion;
import com.oriontek.clientes.domain.TipoDireccion;
import com.oriontek.clientes.dto.DireccionResponse;
import com.oriontek.clientes.exception.ResourceNotFoundException;
import com.oriontek.clientes.mapper.ClienteMapper;
import com.oriontek.clientes.repository.ClienteRepository;
import com.oriontek.clientes.repository.DireccionRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DireccionQueryHandlerTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private DireccionRepository direccionRepository;

    private DireccionQueryHandler handler;

    @BeforeEach
    void setUp() {
        handler = new DireccionQueryHandler(clienteRepository, direccionRepository, new ClienteMapper());
    }

    @Test
    void listarDireccionesPorClienteRetornaLista() {
        Cliente cliente = new Cliente("Ana", "López", "001-1111111-1", "ana@oriontek.do", "809-555-1111");
        cliente.setId(1L);

        Direccion d1 = new Direccion();
        d1.setId(10L);
        d1.setCliente(cliente);
        d1.setTipo(TipoDireccion.OFICINA);
        d1.setCalle("Av. Lincoln");
        d1.setNumero("20");
        d1.setSector("Piantini");
        d1.setCiudad("Santo Domingo");
        d1.setProvincia("Distrito Nacional");
        d1.setPrincipal(true);

        when(clienteRepository.existsById(1L)).thenReturn(true);
        when(direccionRepository.findByClienteIdOrderByPrincipalDescIdAsc(1L)).thenReturn(List.of(d1));

        List<DireccionResponse> direcciones = handler.handle(new ListarDireccionesPorClienteQuery(1L));

        assertThat(direcciones).hasSize(1);
        assertThat(direcciones.get(0).id()).isEqualTo(10L);
        assertThat(direcciones.get(0).clienteId()).isEqualTo(1L);
    }

    @Test
    void listarDireccionesClienteInexistenteLanzaNotFound() {
        when(clienteRepository.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> handler.handle(new ListarDireccionesPorClienteQuery(404L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void obtenerDireccionPorIdRetornaDetalle() {
        Cliente cliente = new Cliente("Ana", "López", "001-1111111-1", "ana@oriontek.do", "809-555-1111");
        cliente.setId(1L);

        Direccion dir = new Direccion();
        dir.setId(15L);
        dir.setCliente(cliente);
        dir.setTipo(TipoDireccion.ENTREGA);
        dir.setCalle("Calle Sol");
        dir.setNumero("8");
        dir.setSector("Centro");
        dir.setCiudad("Santiago");
        dir.setProvincia("Santiago");
        dir.setPrincipal(false);

        when(direccionRepository.findByIdAndClienteId(15L, 1L)).thenReturn(Optional.of(dir));

        DireccionResponse response = handler.handle(new ObtenerDireccionPorIdQuery(1L, 15L));

        assertThat(response.id()).isEqualTo(15L);
        assertThat(response.tipo()).isEqualTo(TipoDireccion.ENTREGA);
    }

    @Test
    void obtenerDireccionInexistenteLanzaNotFound() {
        when(direccionRepository.findByIdAndClienteId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new ObtenerDireccionPorIdQuery(1L, 99L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

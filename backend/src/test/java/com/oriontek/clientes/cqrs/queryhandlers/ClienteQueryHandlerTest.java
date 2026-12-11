package com.oriontek.clientes.cqrs.queryhandlers;

import com.oriontek.clientes.cqrs.queries.ListarClientesQuery;
import com.oriontek.clientes.cqrs.queries.ObtenerClientePorIdQuery;
import com.oriontek.clientes.domain.Cliente;
import com.oriontek.clientes.domain.Direccion;
import com.oriontek.clientes.domain.TipoDireccion;
import com.oriontek.clientes.dto.ClienteResponse;
import com.oriontek.clientes.dto.ClienteResumenResponse;
import com.oriontek.clientes.dto.PageResponse;
import com.oriontek.clientes.exception.ResourceNotFoundException;
import com.oriontek.clientes.mapper.ClienteMapper;
import com.oriontek.clientes.repository.ClienteRepository;
import com.oriontek.clientes.repository.DireccionRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteQueryHandlerTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private DireccionRepository direccionRepository;

    private ClienteQueryHandler handler;

    @BeforeEach
    void setUp() {
        handler = new ClienteQueryHandler(clienteRepository, direccionRepository, new ClienteMapper());
    }

    @Test
    void listarClientesNormalizaPaginacionYAgrupaDireccionesEnBatch() {
        Cliente c1 = new Cliente("Ana", "López", "001-1111111-1", "ana@oriontek.do", "809-555-1111");
        c1.setId(1L);
        Cliente c2 = new Cliente("Luis", "Mora", "001-2222222-2", "luis@oriontek.do", "809-555-2222");
        c2.setId(2L);

        Direccion d1 = new Direccion();
        d1.setId(10L);
        d1.setCliente(c1);
        d1.setTipo(TipoDireccion.RESIDENCIAL);
        d1.setCalle("Av. Churchill");
        d1.setNumero("100");
        d1.setSector("Piantini");
        d1.setCiudad("Santo Domingo");
        d1.setProvincia("Distrito Nacional");
        d1.setPrincipal(true);

        when(clienteRepository.buscarConFiltros(eq("ana"), eq(true), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(c1, c2)));
        when(direccionRepository.findByClienteIdInOrderByPrincipalDescIdAsc(List.of(1L, 2L)))
                .thenReturn(List.of(d1));

        PageResponse<ClienteResumenResponse> result = handler.handle(new ListarClientesQuery("  ana ", true, -3, 200));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(clienteRepository).buscarConFiltros(eq("ana"), eq(true), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageNumber()).isEqualTo(0);
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(50);

        assertThat(result.content()).hasSize(2);
        assertThat(result.content().get(0).totalDirecciones()).isEqualTo(1);
        assertThat(result.content().get(0).direccionPrincipalResumen()).contains("Av. Churchill #100");
        assertThat(result.content().get(1).totalDirecciones()).isEqualTo(0);
        assertThat(result.content().get(1).direccionPrincipalResumen()).isNull();
    }

    @Test
    void listarClientesVacioNoConsultaDirecciones() {
        when(clienteRepository.buscarConFiltros(eq(null), eq(null), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        PageResponse<ClienteResumenResponse> result = handler.handle(new ListarClientesQuery(null, null, 0, 0));

        assertThat(result.content()).isEmpty();
        verifyNoInteractions(direccionRepository);
    }

    @Test
    void obtenerPorIdRetornaClienteDetalle() {
        Cliente cliente = new Cliente("Ana", "López", "001-1111111-1", "ana@oriontek.do", "809-555-1111");
        cliente.setId(7L);
        when(clienteRepository.findWithDireccionesById(7L)).thenReturn(Optional.of(cliente));

        ClienteResponse response = handler.handle(new ObtenerClientePorIdQuery(7L));

        assertThat(response.id()).isEqualTo(7L);
        assertThat(response.nombre()).isEqualTo("Ana");
    }

    @Test
    void obtenerPorIdInexistenteLanzaNotFound() {
        when(clienteRepository.findWithDireccionesById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new ObtenerClientePorIdQuery(99L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

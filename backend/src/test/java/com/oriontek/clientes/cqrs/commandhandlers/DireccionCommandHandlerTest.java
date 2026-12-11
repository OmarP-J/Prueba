package com.oriontek.clientes.cqrs.commandhandlers;

import com.oriontek.clientes.cqrs.commands.ActualizarDireccionCommand;
import com.oriontek.clientes.cqrs.commands.AgregarDireccionCommand;
import com.oriontek.clientes.cqrs.commands.EliminarDireccionCommand;
import com.oriontek.clientes.cqrs.commands.MarcarDireccionPrincipalCommand;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DireccionCommandHandlerTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private DireccionRepository direccionRepository;

    private DireccionCommandHandler handler;

    @BeforeEach
    void setUp() {
        handler = new DireccionCommandHandler(clienteRepository, direccionRepository, new ClienteMapper());
    }

    @Test
    void agregarDireccionAClienteInexistenteLanzaNotFound() {
        AgregarDireccionCommand command = new AgregarDireccionCommand(
                404L, TipoDireccion.ENTREGA, "Calle Sol", "12", "Centro",
                "Santiago", "Santiago", "51000", "República Dominicana", null, true
        );
        when(clienteRepository.findWithDireccionesById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(command))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void actualizarDireccionPrincipalAFalsePromueveOtraDireccion() {
        Cliente cliente = new Cliente("Carlos", "Ruiz", "001-3333333-3", "carlos@oriontek.do", "809-555-3333");
        cliente.setId(1L);

        Direccion d1 = new Direccion();
        d1.setId(10L);
        d1.setCalle("Calle 1");
        d1.setNumero("1");
        d1.setSector("Naco");
        d1.setCiudad("Santo Domingo");
        d1.setProvincia("Distrito Nacional");
        d1.setPrincipal(true);

        Direccion d2 = new Direccion();
        d2.setId(20L);
        d2.setCalle("Calle 2");
        d2.setNumero("2");
        d2.setSector("Piantini");
        d2.setCiudad("Santo Domingo");
        d2.setProvincia("Distrito Nacional");
        d2.setPrincipal(false);

        cliente.agregarDireccion(d1);
        cliente.agregarDireccion(d2);

        when(clienteRepository.findWithDireccionesById(1L)).thenReturn(Optional.of(cliente));

        ActualizarDireccionCommand command = new ActualizarDireccionCommand(
                1L, 10L, TipoDireccion.OFICINA, "Calle 1 Editada", "1B", "Naco",
                "Santo Domingo", "Distrito Nacional", "10118", "República Dominicana", "Piso 2", false
        );

        DireccionResponse response = handler.handle(command);

        assertThat(response.principal()).isFalse();
        assertThat(d2.isPrincipal()).isTrue();
    }

    @Test
    void eliminarDireccionPrincipalPromueveLaSiguienteDisponible() {
        Cliente cliente = new Cliente("Carlos", "Ruiz", "001-3333333-3", "carlos@oriontek.do", "809-555-3333");
        cliente.setId(1L);

        Direccion principal = new Direccion();
        principal.setId(10L);
        principal.setCliente(cliente);
        principal.setPrincipal(true);

        Direccion secundaria = new Direccion();
        secundaria.setId(20L);
        secundaria.setCliente(cliente);
        secundaria.setPrincipal(false);

        when(direccionRepository.findByIdAndClienteId(10L, 1L)).thenReturn(Optional.of(principal));
        when(direccionRepository.findByClienteIdOrderByPrincipalDescIdAsc(1L)).thenReturn(List.of(secundaria));

        handler.handle(new EliminarDireccionCommand(1L, 10L));

        verify(direccionRepository).delete(principal);
        verify(direccionRepository).save(secundaria);
        assertThat(secundaria.isPrincipal()).isTrue();
    }

    @Test
    void actualizarUnicaDireccionConPrincipalFalseLaMantienePrincipal() {
        Cliente cliente = new Cliente("Carlos", "Ruiz", "001-3333333-3", "carlos@oriontek.do", "809-555-3333");
        cliente.setId(1L);

        Direccion unica = new Direccion();
        unica.setId(10L);
        unica.setCalle("Calle 1");
        unica.setNumero("1");
        unica.setSector("Naco");
        unica.setCiudad("Santo Domingo");
        unica.setProvincia("Distrito Nacional");
        unica.setPrincipal(true);
        cliente.agregarDireccion(unica);

        when(clienteRepository.findWithDireccionesById(1L)).thenReturn(Optional.of(cliente));

        ActualizarDireccionCommand command = new ActualizarDireccionCommand(
                1L, 10L, TipoDireccion.RESIDENCIAL, "Calle 1", "1", "Naco",
                "Santo Domingo", "Distrito Nacional", null, "República Dominicana", null, false
        );

        DireccionResponse response = handler.handle(command);

        assertThat(response.principal()).isTrue();
    }

    @Test
    void marcarDireccionPrincipalCambiaLaDireccionSeleccionada() {
        Cliente cliente = new Cliente("Carlos", "Ruiz", "001-3333333-3", "carlos@oriontek.do", "809-555-3333");
        cliente.setId(1L);

        Direccion d1 = new Direccion();
        d1.setId(10L);
        d1.setPrincipal(true);

        Direccion d2 = new Direccion();
        d2.setId(20L);
        d2.setPrincipal(false);

        cliente.agregarDireccion(d1);
        cliente.agregarDireccion(d2);

        when(clienteRepository.findWithDireccionesById(1L)).thenReturn(Optional.of(cliente));

        DireccionResponse response = handler.handle(new MarcarDireccionPrincipalCommand(1L, 20L));

        assertThat(response.principal()).isTrue();
        assertThat(d1.isPrincipal()).isFalse();
        assertThat(d2.isPrincipal()).isTrue();
    }

    @Test
    void actualizarDireccionDeOtroClienteLanzaNotFound() {
        Cliente cliente = new Cliente("Carlos", "Ruiz", "001-3333333-3", "carlos@oriontek.do", "809-555-3333");
        cliente.setId(1L);
        when(clienteRepository.findWithDireccionesById(1L)).thenReturn(Optional.of(cliente));

        ActualizarDireccionCommand command = new ActualizarDireccionCommand(
                1L, 999L, TipoDireccion.OFICINA, "Calle X", "1", "Naco",
                "Santo Domingo", "Distrito Nacional", null, "República Dominicana", null, false
        );

        assertThatThrownBy(() -> handler.handle(command))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

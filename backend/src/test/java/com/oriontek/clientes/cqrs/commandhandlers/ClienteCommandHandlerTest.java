package com.oriontek.clientes.cqrs.commandhandlers;

import com.oriontek.clientes.cqrs.commands.ActualizarClienteCommand;
import com.oriontek.clientes.cqrs.commands.CrearClienteCommand;
import com.oriontek.clientes.cqrs.commands.EliminarClienteCommand;
import com.oriontek.clientes.domain.Cliente;
import com.oriontek.clientes.domain.TipoDireccion;
import com.oriontek.clientes.dto.ClienteResponse;
import com.oriontek.clientes.dto.DireccionRequest;
import com.oriontek.clientes.exception.BusinessRuleException;
import com.oriontek.clientes.exception.ResourceNotFoundException;
import com.oriontek.clientes.mapper.ClienteMapper;
import com.oriontek.clientes.repository.ClienteRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteCommandHandlerTest {

    @Mock
    private ClienteRepository clienteRepository;

    private ClienteCommandHandler handler;

    @BeforeEach
    void setUp() {
        handler = new ClienteCommandHandler(clienteRepository, new ClienteMapper());
    }

    @Test
    void crearClienteConMultiplesDireccionesNormalizaDatosYGuarda() {
        DireccionRequest dir1 = new DireccionRequest(
                TipoDireccion.RESIDENCIAL, "Av. Tiradentes", "45", "Naco",
                "Santo Domingo", "Distrito Nacional", "10118", "República Dominicana", "Frente al parque", false
        );
        DireccionRequest dir2 = new DireccionRequest(
                TipoDireccion.OFICINA, "Av. Abraham Lincoln", "200", "Piantini",
                "Santo Domingo", "Distrito Nacional", "10127", "República Dominicana", "Torre Corporativa", true
        );
        CrearClienteCommand command = new CrearClienteCommand(
                "  María  ", " Rodríguez ", " 001-1111111-1 ", " MARIA@ORIONTEK.DO ", " 809-555-1234 ", true, List.of(dir1, dir2)
        );

        when(clienteRepository.existsByDocumentoIdentidadIgnoreCase("001-1111111-1")).thenReturn(false);
        when(clienteRepository.existsByCorreoIgnoreCase("maria@oriontek.do")).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> {
            Cliente c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        ClienteResponse response = handler.handle(command);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nombre()).isEqualTo("María");
        assertThat(response.correo()).isEqualTo("maria@oriontek.do");
        assertThat(response.direcciones()).hasSize(2);
        assertThat(response.direcciones().get(0).principal()).isFalse();
        assertThat(response.direcciones().get(1).principal()).isTrue();
    }

    @Test
    void crearClienteConDocumentoDuplicadoLanzaExcepcionDeNegocio() {
        CrearClienteCommand command = new CrearClienteCommand(
                "Juan", "Díaz", "001-2222222-2", "juan@oriontek.do", "809-555-0000", true, List.of()
        );
        when(clienteRepository.existsByDocumentoIdentidadIgnoreCase("001-2222222-2")).thenReturn(true);

        assertThatThrownBy(() -> handler.handle(command))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("documento");
    }

    @Test
    void crearClienteConCorreoDuplicadoLanzaExcepcionDeNegocio() {
        CrearClienteCommand command = new CrearClienteCommand(
                "Juan", "Díaz", "001-2222222-2", "juan@oriontek.do", "809-555-0000", true, List.of()
        );
        when(clienteRepository.existsByDocumentoIdentidadIgnoreCase("001-2222222-2")).thenReturn(false);
        when(clienteRepository.existsByCorreoIgnoreCase("juan@oriontek.do")).thenReturn(true);

        assertThatThrownBy(() -> handler.handle(command))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("correo");
    }

    @Test
    void crearClienteConTelefonoDuplicadoLanzaExcepcionDeNegocio() {
        CrearClienteCommand command = new CrearClienteCommand(
                "Juan", "Díaz", "001-2222222-2", "juan@oriontek.do", " 809-555-0000 ", true, List.of()
        );
        when(clienteRepository.existsByDocumentoIdentidadIgnoreCase("001-2222222-2")).thenReturn(false);
        when(clienteRepository.existsByCorreoIgnoreCase("juan@oriontek.do")).thenReturn(false);
        when(clienteRepository.existsByTelefono("809-555-0000")).thenReturn(true);

        assertThatThrownBy(() -> handler.handle(command))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("teléfono")
                .extracting(ex -> ((BusinessRuleException) ex).getCampo())
                .isEqualTo("telefono");
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void actualizarClienteConTelefonoDeOtroClienteLanzaExcepcionDeNegocio() {
        Cliente existente = new Cliente("Juan", "Díaz", "001-2222222-2", "juan@oriontek.do", "809-555-0000");
        existente.setId(7L);
        ActualizarClienteCommand command = new ActualizarClienteCommand(
                7L, "Juan", "Díaz", "001-2222222-2", "juan@oriontek.do", "809-555-1111", true
        );
        when(clienteRepository.findWithDireccionesById(7L)).thenReturn(Optional.of(existente));
        when(clienteRepository.existsByDocumentoIdentidadIgnoreCaseAndIdNot("001-2222222-2", 7L)).thenReturn(false);
        when(clienteRepository.existsByCorreoIgnoreCaseAndIdNot("juan@oriontek.do", 7L)).thenReturn(false);
        when(clienteRepository.existsByTelefonoAndIdNot("809-555-1111", 7L)).thenReturn(true);

        assertThatThrownBy(() -> handler.handle(command))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("teléfono");
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void actualizarClienteConservandoSuPropioTelefonoSeGuarda() {
        Cliente existente = new Cliente("Juan", "Díaz", "001-2222222-2", "juan@oriontek.do", "809-555-0000");
        existente.setId(7L);
        ActualizarClienteCommand command = new ActualizarClienteCommand(
                7L, "Juan Carlos", "Díaz", "001-2222222-2", "juan@oriontek.do", "809-555-0000", true
        );
        when(clienteRepository.findWithDireccionesById(7L)).thenReturn(Optional.of(existente));
        when(clienteRepository.existsByTelefonoAndIdNot("809-555-0000", 7L)).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        ClienteResponse response = handler.handle(command);

        assertThat(response.nombre()).isEqualTo("Juan Carlos");
        assertThat(response.telefono()).isEqualTo("809-555-0000");
    }

    @Test
    void actualizarClienteInexistenteLanzaNotFound() {
        ActualizarClienteCommand command = new ActualizarClienteCommand(
                99L, "Juan", "Díaz", "001-2222222-2", "juan@oriontek.do", "809-555-0000", true
        );
        when(clienteRepository.findWithDireccionesById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(command))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void eliminarClienteExistenteInvocaDeleteById() {
        when(clienteRepository.existsById(5L)).thenReturn(true);

        handler.handle(new EliminarClienteCommand(5L));

        verify(clienteRepository).deleteById(5L);
    }
}

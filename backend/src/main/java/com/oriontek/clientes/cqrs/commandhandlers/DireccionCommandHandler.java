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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handler de comandos (lado de escritura CQRS) para la gestión de las N direcciones de cada cliente.
 */
@Service
public class DireccionCommandHandler {

    private final ClienteRepository clienteRepository;
    private final DireccionRepository direccionRepository;
    private final ClienteMapper clienteMapper;

    public DireccionCommandHandler(
            ClienteRepository clienteRepository,
            DireccionRepository direccionRepository,
            ClienteMapper clienteMapper
    ) {
        this.clienteRepository = clienteRepository;
        this.direccionRepository = direccionRepository;
        this.clienteMapper = clienteMapper;
    }

    @Transactional
    public DireccionResponse handle(AgregarDireccionCommand command) {
        Cliente cliente = clienteRepository.findWithDireccionesById(command.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + command.clienteId()));

        Direccion nueva = construirDireccion(
                command.tipo(),
                command.calle(),
                command.numero(),
                command.sector(),
                command.ciudad(),
                command.provincia(),
                command.codigoPostal(),
                command.pais(),
                command.referencia(),
                command.principal()
        );

        cliente.agregarDireccion(nueva);
        Direccion guardada = direccionRepository.saveAndFlush(nueva);

        return clienteMapper.toDireccionResponse(guardada);
    }

    @Transactional
    public DireccionResponse handle(ActualizarDireccionCommand command) {
        Cliente cliente = clienteRepository.findWithDireccionesById(command.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + command.clienteId()));

        Direccion direccion = cliente.getDirecciones().stream()
                .filter(d -> d.getId().equals(command.direccionId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Dirección " + command.direccionId() + " no encontrada para el cliente " + command.clienteId()));

        aplicarDatos(
                direccion,
                command.tipo(),
                command.calle(),
                command.numero(),
                command.sector(),
                command.ciudad(),
                command.provincia(),
                command.codigoPostal(),
                command.pais(),
                command.referencia()
        );

        if (command.principal()) {
            cliente.marcarDireccionComoPrincipal(direccion.getId());
        } else if (direccion.isPrincipal()) {
            Direccion otra = cliente.getDirecciones().stream()
                    .filter(d -> !d.getId().equals(direccion.getId()))
                    .findFirst()
                    .orElse(null);
            if (otra != null) {
                direccion.setPrincipal(false);
                otra.setPrincipal(true);
            }
        }

        clienteRepository.save(cliente);
        return clienteMapper.toDireccionResponse(direccion);
    }

    @Transactional
    public DireccionResponse handle(MarcarDireccionPrincipalCommand command) {
        Cliente cliente = clienteRepository.findWithDireccionesById(command.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + command.clienteId()));

        Direccion objetivo = cliente.getDirecciones().stream()
                .filter(d -> d.getId().equals(command.direccionId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Dirección " + command.direccionId() + " no encontrada para el cliente " + command.clienteId()));

        cliente.marcarDireccionComoPrincipal(objetivo.getId());
        clienteRepository.save(cliente);
        return clienteMapper.toDireccionResponse(objetivo);
    }

    @Transactional
    public void handle(EliminarDireccionCommand command) {
        Direccion direccion = direccionRepository.findByIdAndClienteId(command.direccionId(), command.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Dirección " + command.direccionId() + " no encontrada para el cliente " + command.clienteId()));

        boolean eraPrincipal = direccion.isPrincipal();
        direccionRepository.delete(direccion);
        direccionRepository.flush();

        // Si se eliminó la dirección principal y quedan otras, promovemos la siguiente para mantener consistencia
        if (eraPrincipal) {
            List<Direccion> restantes = direccionRepository.findByClienteIdOrderByPrincipalDescIdAsc(command.clienteId());
            if (!restantes.isEmpty()) {
                restantes.get(0).setPrincipal(true);
                direccionRepository.save(restantes.get(0));
            }
        }
    }

    static Direccion construirDireccion(
            TipoDireccion tipo,
            String calle,
            String numero,
            String sector,
            String ciudad,
            String provincia,
            String codigoPostal,
            String pais,
            String referencia,
            boolean principal
    ) {
        Direccion direccion = new Direccion();
        aplicarDatos(direccion, tipo, calle, numero, sector, ciudad, provincia, codigoPostal, pais, referencia);
        direccion.setPrincipal(principal);
        return direccion;
    }

    private static void aplicarDatos(
            Direccion direccion,
            TipoDireccion tipo,
            String calle,
            String numero,
            String sector,
            String ciudad,
            String provincia,
            String codigoPostal,
            String pais,
            String referencia
    ) {
        direccion.setTipo(tipo);
        direccion.setCalle(calle.trim());
        direccion.setNumero(numero.trim());
        direccion.setSector(sector.trim());
        direccion.setCiudad(ciudad.trim());
        direccion.setProvincia(provincia.trim());
        direccion.setCodigoPostal(codigoPostal != null && !codigoPostal.isBlank() ? codigoPostal.trim() : null);
        direccion.setPais(pais.trim());
        direccion.setReferencia(referencia != null && !referencia.isBlank() ? referencia.trim() : null);
    }
}

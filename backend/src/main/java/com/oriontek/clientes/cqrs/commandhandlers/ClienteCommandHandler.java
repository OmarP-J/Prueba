package com.oriontek.clientes.cqrs.commandhandlers;

import com.oriontek.clientes.cqrs.commands.ActualizarClienteCommand;
import com.oriontek.clientes.cqrs.commands.CrearClienteCommand;
import com.oriontek.clientes.cqrs.commands.EliminarClienteCommand;
import com.oriontek.clientes.domain.Cliente;
import com.oriontek.clientes.domain.Direccion;
import com.oriontek.clientes.dto.ClienteResponse;
import com.oriontek.clientes.dto.DireccionRequest;
import com.oriontek.clientes.exception.BusinessRuleException;
import com.oriontek.clientes.exception.ResourceNotFoundException;
import com.oriontek.clientes.mapper.ClienteMapper;
import com.oriontek.clientes.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handler de comandos (lado de escritura CQRS) para el agregado Cliente.
 */
@Service
public class ClienteCommandHandler {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    public ClienteCommandHandler(ClienteRepository clienteRepository, ClienteMapper clienteMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
    }

    @Transactional
    public ClienteResponse handle(CrearClienteCommand command) {
        String documento = command.documentoIdentidad().trim();
        String correo = command.correo().trim().toLowerCase();

        if (clienteRepository.existsByDocumentoIdentidadIgnoreCase(documento)) {
            throw new BusinessRuleException("Ya existe un cliente registrado con el documento: " + documento);
        }
        if (clienteRepository.existsByCorreoIgnoreCase(correo)) {
            throw new BusinessRuleException("Ya existe un cliente registrado con el correo: " + correo);
        }

        Cliente cliente = new Cliente(
                command.nombre().trim(),
                command.apellido().trim(),
                documento,
                correo,
                command.telefono().trim()
        );
        if (command.activo() != null) {
            cliente.setActivo(command.activo());
        }

        if (command.direcciones() != null) {
            for (DireccionRequest dirReq : command.direcciones()) {
                Direccion direccion = DireccionCommandHandler.construirDireccion(
                        dirReq.tipo(),
                        dirReq.calle(),
                        dirReq.numero(),
                        dirReq.sector(),
                        dirReq.ciudad(),
                        dirReq.provincia(),
                        dirReq.codigoPostal(),
                        dirReq.pais(),
                        dirReq.referencia(),
                        dirReq.principal()
                );
                cliente.agregarDireccion(direccion);
            }
        }

        Cliente guardado = clienteRepository.save(cliente);
        return clienteMapper.toClienteResponse(guardado);
    }

    @Transactional
    public ClienteResponse handle(ActualizarClienteCommand command) {
        Cliente cliente = clienteRepository.findWithDireccionesById(command.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + command.clienteId()));

        String documento = command.documentoIdentidad().trim();
        String correo = command.correo().trim().toLowerCase();

        if (clienteRepository.existsByDocumentoIdentidadIgnoreCaseAndIdNot(documento, cliente.getId())) {
            throw new BusinessRuleException("Otro cliente ya utiliza el documento: " + documento);
        }
        if (clienteRepository.existsByCorreoIgnoreCaseAndIdNot(correo, cliente.getId())) {
            throw new BusinessRuleException("Otro cliente ya utiliza el correo: " + correo);
        }

        cliente.setNombre(command.nombre().trim());
        cliente.setApellido(command.apellido().trim());
        cliente.setDocumentoIdentidad(documento);
        cliente.setCorreo(correo);
        cliente.setTelefono(command.telefono().trim());
        if (command.activo() != null) {
            cliente.setActivo(command.activo());
        }

        Cliente actualizado = clienteRepository.save(cliente);
        return clienteMapper.toClienteResponse(actualizado);
    }

    @Transactional
    public void handle(EliminarClienteCommand command) {
        if (!clienteRepository.existsById(command.clienteId())) {
            throw new ResourceNotFoundException("Cliente no encontrado con ID: " + command.clienteId());
        }
        clienteRepository.deleteById(command.clienteId());
    }
}

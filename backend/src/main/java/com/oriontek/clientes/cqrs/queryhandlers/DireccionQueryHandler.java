package com.oriontek.clientes.cqrs.queryhandlers;

import com.oriontek.clientes.cqrs.queries.ListarDireccionesPorClienteQuery;
import com.oriontek.clientes.cqrs.queries.ObtenerDireccionPorIdQuery;
import com.oriontek.clientes.domain.Direccion;
import com.oriontek.clientes.dto.DireccionResponse;
import com.oriontek.clientes.exception.ResourceNotFoundException;
import com.oriontek.clientes.mapper.ClienteMapper;
import com.oriontek.clientes.repository.ClienteRepository;
import com.oriontek.clientes.repository.DireccionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DireccionQueryHandler {

    private final ClienteRepository clienteRepository;
    private final DireccionRepository direccionRepository;
    private final ClienteMapper clienteMapper;

    public DireccionQueryHandler(
            ClienteRepository clienteRepository,
            DireccionRepository direccionRepository,
            ClienteMapper clienteMapper
    ) {
        this.clienteRepository = clienteRepository;
        this.direccionRepository = direccionRepository;
        this.clienteMapper = clienteMapper;
    }

    public List<DireccionResponse> handle(ListarDireccionesPorClienteQuery query) {
        if (!clienteRepository.existsById(query.clienteId())) {
            throw new ResourceNotFoundException("Cliente no encontrado con ID: " + query.clienteId());
        }
        return direccionRepository.findByClienteIdOrderByPrincipalDescIdAsc(query.clienteId())
                .stream()
                .map(clienteMapper::toDireccionResponse)
                .toList();
    }

    public DireccionResponse handle(ObtenerDireccionPorIdQuery query) {
        Direccion direccion = direccionRepository.findByIdAndClienteId(query.direccionId(), query.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Dirección " + query.direccionId() + " no encontrada para el cliente " + query.clienteId()));
        return clienteMapper.toDireccionResponse(direccion);
    }
}

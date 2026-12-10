package com.oriontek.clientes.cqrs.queryhandlers;

import com.oriontek.clientes.cqrs.queries.ListarClientesQuery;
import com.oriontek.clientes.cqrs.queries.ObtenerClientePorIdQuery;
import com.oriontek.clientes.domain.Cliente;
import com.oriontek.clientes.domain.Direccion;
import com.oriontek.clientes.dto.ClienteResponse;
import com.oriontek.clientes.dto.ClienteResumenResponse;
import com.oriontek.clientes.dto.PageResponse;
import com.oriontek.clientes.exception.ResourceNotFoundException;
import com.oriontek.clientes.mapper.ClienteMapper;
import com.oriontek.clientes.repository.ClienteRepository;
import com.oriontek.clientes.repository.DireccionRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handler de consultas (lado de lectura CQRS) para Cliente.
 * Usa transacciones de solo lectura y evita problemas N+1 al agrupar direcciones en batch.
 */
@Service
@Transactional(readOnly = true)
public class ClienteQueryHandler {

    private final ClienteRepository clienteRepository;
    private final DireccionRepository direccionRepository;
    private final ClienteMapper clienteMapper;

    public ClienteQueryHandler(
            ClienteRepository clienteRepository,
            DireccionRepository direccionRepository,
            ClienteMapper clienteMapper
    ) {
        this.clienteRepository = clienteRepository;
        this.direccionRepository = direccionRepository;
        this.clienteMapper = clienteMapper;
    }

    public PageResponse<ClienteResumenResponse> handle(ListarClientesQuery query) {
        int page = Math.max(query.page(), 0);
        int size = Math.min(Math.max(query.size(), 1), 50);

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "fechaCreacion"));
        String searchTerm = query.search() != null ? query.search().trim() : null;

        Page<Cliente> pagina = clienteRepository.buscarConFiltros(searchTerm, query.soloActivos(), pageable);
        List<Long> ids = pagina.getContent().stream().map(Cliente::getId).toList();

        Map<Long, List<Direccion>> direccionesPorCliente = ids.isEmpty()
                ? Map.of()
                : direccionRepository.findByClienteIdInOrderByPrincipalDescIdAsc(ids)
                        .stream()
                        .collect(Collectors.groupingBy(d -> d.getCliente().getId()));

        List<ClienteResumenResponse> items = pagina.getContent().stream()
                .map(cliente -> {
                    List<Direccion> dirs = direccionesPorCliente.getOrDefault(cliente.getId(), List.of());
                    Direccion principal = dirs.stream().filter(Direccion::isPrincipal).findFirst()
                            .orElse(dirs.isEmpty() ? null : dirs.get(0));
                    return clienteMapper.toClienteResumenResponse(cliente, dirs.size(), principal);
                })
                .toList();

        return new PageResponse<>(
                items,
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isLast()
        );
    }

    public ClienteResponse handle(ObtenerClientePorIdQuery query) {
        Cliente cliente = clienteRepository.findWithDireccionesById(query.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + query.clienteId()));
        return clienteMapper.toClienteResponse(cliente);
    }
}

package com.oriontek.clientes.cqrs.queries;

public record ListarClientesQuery(
        String search,
        Boolean soloActivos,
        int page,
        int size
) {
}

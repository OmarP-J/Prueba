package com.oriontek.clientes.cqrs.commands;

public record EliminarDireccionCommand(Long clienteId, Long direccionId) {
}

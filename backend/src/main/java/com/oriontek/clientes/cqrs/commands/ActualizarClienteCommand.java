package com.oriontek.clientes.cqrs.commands;

public record ActualizarClienteCommand(
        Long clienteId,
        String nombre,
        String apellido,
        String documentoIdentidad,
        String correo,
        String telefono,
        Boolean activo
) {
}

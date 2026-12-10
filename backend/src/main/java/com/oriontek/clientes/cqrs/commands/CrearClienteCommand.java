package com.oriontek.clientes.cqrs.commands;

import com.oriontek.clientes.dto.DireccionRequest;
import java.util.List;

public record CrearClienteCommand(
        String nombre,
        String apellido,
        String documentoIdentidad,
        String correo,
        String telefono,
        Boolean activo,
        List<DireccionRequest> direcciones
) {
}

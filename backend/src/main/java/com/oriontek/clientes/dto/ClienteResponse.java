package com.oriontek.clientes.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Vista detallada de un cliente incluyendo todas sus N direcciones.
 */
public record ClienteResponse(
        Long id,
        String nombre,
        String apellido,
        String documentoIdentidad,
        String correo,
        String telefono,
        boolean activo,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion,
        List<DireccionResponse> direcciones
) {
}

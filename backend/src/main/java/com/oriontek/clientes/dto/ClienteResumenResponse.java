package com.oriontek.clientes.dto;

import java.time.LocalDateTime;

public record ClienteResumenResponse(
        Long id,
        String nombre,
        String apellido,
        String documentoIdentidad,
        String correo,
        String telefono,
        boolean activo,
        int totalDirecciones,
        String direccionPrincipalResumen,
        LocalDateTime fechaCreacion
) {
}

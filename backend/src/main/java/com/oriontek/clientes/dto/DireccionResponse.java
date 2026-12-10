package com.oriontek.clientes.dto;

import com.oriontek.clientes.domain.TipoDireccion;
import java.time.LocalDateTime;

public record DireccionResponse(
        Long id,
        Long clienteId,
        TipoDireccion tipo,
        String calle,
        String numero,
        String sector,
        String ciudad,
        String provincia,
        String codigoPostal,
        String pais,
        String referencia,
        boolean principal,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
}

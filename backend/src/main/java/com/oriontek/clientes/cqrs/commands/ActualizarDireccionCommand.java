package com.oriontek.clientes.cqrs.commands;

import com.oriontek.clientes.domain.TipoDireccion;

public record ActualizarDireccionCommand(
        Long clienteId,
        Long direccionId,
        TipoDireccion tipo,
        String calle,
        String numero,
        String sector,
        String ciudad,
        String provincia,
        String codigoPostal,
        String pais,
        String referencia,
        boolean principal
) {
}

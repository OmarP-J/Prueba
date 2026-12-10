package com.oriontek.clientes.dto;

import com.oriontek.clientes.domain.TipoDireccion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DireccionRequest(
        @NotNull(message = "El tipo de dirección es obligatorio")
        TipoDireccion tipo,

        @NotBlank(message = "La calle es obligatoria")
        @Size(max = 150, message = "La calle no puede superar 150 caracteres")
        String calle,

        @NotBlank(message = "El número es obligatorio")
        @Size(max = 30, message = "El número no puede superar 30 caracteres")
        String numero,

        @NotBlank(message = "El sector es obligatorio")
        @Size(max = 100, message = "El sector no puede superar 100 caracteres")
        String sector,

        @NotBlank(message = "La ciudad es obligatoria")
        @Size(max = 100, message = "La ciudad no puede superar 100 caracteres")
        String ciudad,

        @NotBlank(message = "La provincia es obligatoria")
        @Size(max = 100, message = "La provincia no puede superar 100 caracteres")
        String provincia,

        @Size(max = 20, message = "El código postal no puede superar 20 caracteres")
        String codigoPostal,

        @NotBlank(message = "El país es obligatorio")
        @Size(max = 80, message = "El país no puede superar 80 caracteres")
        String pais,

        @Size(max = 250, message = "La referencia no puede superar 250 caracteres")
        String referencia,

        boolean principal
) {
}

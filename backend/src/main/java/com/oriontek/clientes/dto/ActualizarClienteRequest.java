package com.oriontek.clientes.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para actualizar los datos generales de un cliente existente.
 * Las direcciones se gestionan a través de /api/clientes/{clienteId}/direcciones.
 */
public record ActualizarClienteRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 100, message = "El apellido no puede superar 100 caracteres")
        String apellido,

        @NotBlank(message = "El documento de identidad es obligatorio")
        @Size(max = 30, message = "El documento no puede superar 30 caracteres")
        String documentoIdentidad,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "El correo electrónico no tiene un formato válido")
        @Size(max = 150, message = "El correo no puede superar 150 caracteres")
        String correo,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^\\s*\\d{7,15}\\s*$",
                message = "El teléfono solo puede contener números, sin guiones ni espacios (entre 7 y 15 dígitos)")
        String telefono,

        Boolean activo
) {
}

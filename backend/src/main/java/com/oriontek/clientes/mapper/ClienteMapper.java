package com.oriontek.clientes.mapper;

import com.oriontek.clientes.domain.Cliente;
import com.oriontek.clientes.domain.Direccion;
import com.oriontek.clientes.dto.ClienteResponse;
import com.oriontek.clientes.dto.ClienteResumenResponse;
import com.oriontek.clientes.dto.DireccionResponse;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Conversor explícito entre entidades de dominio y DTOs de lectura.
 */
@Component
public class ClienteMapper {

    public DireccionResponse toDireccionResponse(Direccion direccion) {
        return new DireccionResponse(
                direccion.getId(),
                direccion.getCliente().getId(),
                direccion.getTipo(),
                direccion.getCalle(),
                direccion.getNumero(),
                direccion.getSector(),
                direccion.getCiudad(),
                direccion.getProvincia(),
                direccion.getCodigoPostal(),
                direccion.getPais(),
                direccion.getReferencia(),
                direccion.isPrincipal(),
                direccion.getFechaCreacion(),
                direccion.getFechaActualizacion()
        );
    }

    public ClienteResponse toClienteResponse(Cliente cliente) {
        List<DireccionResponse> direcciones = cliente.getDirecciones()
                .stream()
                .map(this::toDireccionResponse)
                .toList();

        return new ClienteResponse(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getApellido(),
                cliente.getDocumentoIdentidad(),
                cliente.getCorreo(),
                cliente.getTelefono(),
                cliente.isActivo(),
                cliente.getFechaCreacion(),
                cliente.getFechaActualizacion(),
                direcciones
        );
    }

    public ClienteResumenResponse toClienteResumenResponse(Cliente cliente, long totalDirecciones, Direccion principal) {
        String resumen = principal == null
                ? null
                : String.format("%s #%s, %s, %s",
                        principal.getCalle(),
                        principal.getNumero(),
                        principal.getSector(),
                        principal.getCiudad());

        return new ClienteResumenResponse(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getApellido(),
                cliente.getDocumentoIdentidad(),
                cliente.getCorreo(),
                cliente.getTelefono(),
                cliente.isActivo(),
                (int) totalDirecciones,
                resumen,
                cliente.getFechaCreacion()
        );
    }
}

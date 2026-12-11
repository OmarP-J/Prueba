package com.oriontek.clientes.controller;

import com.oriontek.clientes.cqrs.commandhandlers.ClienteCommandHandler;
import com.oriontek.clientes.cqrs.commands.ActualizarClienteCommand;
import com.oriontek.clientes.cqrs.commands.CrearClienteCommand;
import com.oriontek.clientes.cqrs.commands.EliminarClienteCommand;
import com.oriontek.clientes.cqrs.queries.ListarClientesQuery;
import com.oriontek.clientes.cqrs.queries.ObtenerClientePorIdQuery;
import com.oriontek.clientes.cqrs.queryhandlers.ClienteQueryHandler;
import com.oriontek.clientes.dto.ActualizarClienteRequest;
import com.oriontek.clientes.dto.ApiErrorResponse;
import com.oriontek.clientes.dto.ClienteRequest;
import com.oriontek.clientes.dto.ClienteResponse;
import com.oriontek.clientes.dto.ClienteResumenResponse;
import com.oriontek.clientes.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Clientes", description = "Operaciones CQRS para el control de clientes de OrionTek")
public class ClienteController {

    private final ClienteCommandHandler commandHandler;
    private final ClienteQueryHandler queryHandler;

    public ClienteController(ClienteCommandHandler commandHandler, ClienteQueryHandler queryHandler) {
        this.commandHandler = commandHandler;
        this.queryHandler = queryHandler;
    }

    @GetMapping
    @Operation(summary = "Listar clientes paginados con búsqueda y filtro de estado")
    public ResponseEntity<PageResponse<ClienteResumenResponse>> listar(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean soloActivos,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(queryHandler.handle(new ListarClientesQuery(search, soloActivos, page, size)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle de un cliente y todas sus direcciones")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ClienteResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(queryHandler.handle(new ObtenerClientePorIdQuery(id)));
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo cliente con 0 o N direcciones iniciales")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Correo o documento duplicado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ClienteResponse> crear(@Valid @RequestBody ClienteRequest request) {
        ClienteResponse creado = commandHandler.handle(new CrearClienteCommand(
                request.nombre(),
                request.apellido(),
                request.documentoIdentidad(),
                request.correo(),
                request.telefono(),
                request.activo(),
                request.direcciones()
        ));

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();

        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar los datos generales de un cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Correo o documento duplicado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<ClienteResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarClienteRequest request
    ) {
        ClienteResponse actualizado = commandHandler.handle(new ActualizarClienteCommand(
                id,
                request.nombre(),
                request.apellido(),
                request.documentoIdentidad(),
                request.correo(),
                request.telefono(),
                request.activo()
        ));
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un cliente y en cascada todas sus direcciones")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cliente eliminado"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        commandHandler.handle(new EliminarClienteCommand(id));
        return ResponseEntity.noContent().build();
    }
}

package com.oriontek.clientes.controller;

import com.oriontek.clientes.cqrs.commandhandlers.DireccionCommandHandler;
import com.oriontek.clientes.cqrs.commands.ActualizarDireccionCommand;
import com.oriontek.clientes.cqrs.commands.AgregarDireccionCommand;
import com.oriontek.clientes.cqrs.commands.EliminarDireccionCommand;
import com.oriontek.clientes.cqrs.commands.MarcarDireccionPrincipalCommand;
import com.oriontek.clientes.cqrs.queries.ListarDireccionesPorClienteQuery;
import com.oriontek.clientes.cqrs.queries.ObtenerDireccionPorIdQuery;
import com.oriontek.clientes.cqrs.queryhandlers.DireccionQueryHandler;
import com.oriontek.clientes.dto.ApiErrorResponse;
import com.oriontek.clientes.dto.DireccionRequest;
import com.oriontek.clientes.dto.DireccionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/clientes/{clienteId}/direcciones")
@Tag(name = "Direcciones", description = "Operaciones CQRS para gestionar las N direcciones de cada cliente")
public class DireccionController {

    private final DireccionCommandHandler commandHandler;
    private final DireccionQueryHandler queryHandler;

    public DireccionController(DireccionCommandHandler commandHandler, DireccionQueryHandler queryHandler) {
        this.commandHandler = commandHandler;
        this.queryHandler = queryHandler;
    }

    @GetMapping
    @Operation(summary = "Listar todas las direcciones asociadas a un cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de direcciones del cliente"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<List<DireccionResponse>> listarPorCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(queryHandler.handle(new ListarDireccionesPorClienteQuery(clienteId)));
    }

    @GetMapping("/{direccionId}")
    @Operation(summary = "Obtener el detalle de una dirección específica de un cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dirección encontrada"),
            @ApiResponse(responseCode = "404", description = "Cliente o dirección no encontrada",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<DireccionResponse> obtenerPorId(
            @PathVariable Long clienteId,
            @PathVariable Long direccionId
    ) {
        return ResponseEntity.ok(queryHandler.handle(new ObtenerDireccionPorIdQuery(clienteId, direccionId)));
    }

    @PostMapping
    @Operation(summary = "Agregar una nueva dirección a un cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Dirección creada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<DireccionResponse> agregar(
            @PathVariable Long clienteId,
            @Valid @RequestBody DireccionRequest request
    ) {
        DireccionResponse creada = commandHandler.handle(new AgregarDireccionCommand(
                clienteId,
                request.tipo(),
                request.calle(),
                request.numero(),
                request.sector(),
                request.ciudad(),
                request.provincia(),
                request.codigoPostal(),
                request.pais(),
                request.referencia(),
                request.principal()
        ));

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();

        return ResponseEntity.created(location).body(creada);
    }

    @PutMapping("/{direccionId}")
    @Operation(summary = "Actualizar una dirección existente de un cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dirección actualizada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cliente o dirección no encontrada",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<DireccionResponse> actualizar(
            @PathVariable Long clienteId,
            @PathVariable Long direccionId,
            @Valid @RequestBody DireccionRequest request
    ) {
        DireccionResponse actualizada = commandHandler.handle(new ActualizarDireccionCommand(
                clienteId,
                direccionId,
                request.tipo(),
                request.calle(),
                request.numero(),
                request.sector(),
                request.ciudad(),
                request.provincia(),
                request.codigoPostal(),
                request.pais(),
                request.referencia(),
                request.principal()
        ));
        return ResponseEntity.ok(actualizada);
    }

    @PatchMapping("/{direccionId}/principal")
    @Operation(summary = "Marcar una dirección como principal para el cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dirección principal actualizada"),
            @ApiResponse(responseCode = "404", description = "Cliente o dirección no encontrada",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<DireccionResponse> marcarPrincipal(
            @PathVariable Long clienteId,
            @PathVariable Long direccionId
    ) {
        return ResponseEntity.ok(commandHandler.handle(new MarcarDireccionPrincipalCommand(clienteId, direccionId)));
    }

    @DeleteMapping("/{direccionId}")
    @Operation(summary = "Eliminar una dirección específica de un cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Dirección eliminada"),
            @ApiResponse(responseCode = "404", description = "Cliente o dirección no encontrada",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    public ResponseEntity<Void> eliminar(
            @PathVariable Long clienteId,
            @PathVariable Long direccionId
    ) {
        commandHandler.handle(new EliminarDireccionCommand(clienteId, direccionId));
        return ResponseEntity.noContent().build();
    }
}

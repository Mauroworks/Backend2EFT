package com.minimarket.controller;

import com.minimarket.entity.Inventario;
import com.minimarket.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/inventario")
@Tag(name = "Inventario", description = "Control de movimientos de stock: entradas, salidas y consultas de inventario por sucursal")
@SecurityRequirement(name = "bearerAuth")
public class InventarioController {

    @Autowired
    private InventarioService inventarioService;

    @Operation(summary = "Consultar historial de movimientos de inventario",
            description = "Retorna todos los registros de entradas y salidas de stock con sus respectivos enlaces de navegación.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Historial de movimientos obtenido exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Inventario.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso restringido: se requiere rol ADMINISTRADOR o CAJERO")
    })
    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR', 'CAJERO')")
    @GetMapping
    public CollectionModel<EntityModel<Inventario>> listarMovimientosDeInventario() {
        List<Inventario> movimientos = inventarioService.findAll();
        List<EntityModel<Inventario>> recursos = movimientos.stream()
                .map(this::toEntityModel)
                .collect(Collectors.toList());
        Link selfLink = WebMvcLinkBuilder.linkTo(InventarioController.class).withSelfRel();
        return CollectionModel.of(recursos, selfLink);
    }

    @Operation(summary = "Detalle de un movimiento de inventario",
            description = "Obtiene la información de un movimiento de stock específico por su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movimiento localizado correctamente"),
            @ApiResponse(responseCode = "404", description = "El movimiento solicitado no existe"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso restringido: se requiere rol ADMINISTRADOR o CAJERO")
    })
    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR', 'CAJERO')")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Inventario>> obtenerMovimientoPorId(
            @Parameter(description = "Identificador del movimiento de inventario", required = true, example = "1")
            @PathVariable Long id) {
        Inventario inventario = inventarioService.findById(id);
        if (inventario != null) {
            return ResponseEntity.ok(toEntityModel(inventario));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Registrar un nuevo movimiento de stock",
            description = "Registra una entrada o salida de productos en el inventario. Solo los administradores pueden realizar esta operación.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movimiento registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Los datos del movimiento son inconsistentes"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PostMapping
    public EntityModel<Inventario> registrarMovimiento(@RequestBody Inventario inventario) {
        Inventario nuevo = inventarioService.save(inventario);
        return toEntityModel(nuevo);
    }

    @Operation(summary = "Modificar un registro de inventario",
            description = "Actualiza los datos de un movimiento de stock existente. Acceso exclusivo para administradores.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movimiento actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "El movimiento a actualizar no fue encontrado"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Inventario>> actualizarMovimiento(@PathVariable Long id, @RequestBody Inventario inventario) {
        Inventario existente = inventarioService.findById(id);
        if (existente != null) {
            inventario.setId(id);
            Inventario actualizado = inventarioService.save(inventario);
            return ResponseEntity.ok(toEntityModel(actualizado));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar un registro de inventario",
            description = "Remueve un movimiento de stock del sistema. Solo accesible por administradores.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Movimiento eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "El registro a eliminar no existe"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMovimiento(@PathVariable Long id) {
        Inventario inventario = inventarioService.findById(id);
        if (inventario != null) {
            inventarioService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private EntityModel<Inventario> toEntityModel(Inventario inventario) {
        Link selfLink = WebMvcLinkBuilder.linkTo(
                WebMvcLinkBuilder.methodOn(InventarioController.class).obtenerMovimientoPorId(inventario.getId())).withSelfRel();
        Link allLink = WebMvcLinkBuilder.linkTo(InventarioController.class).withRel("inventario");
        EntityModel<Inventario> model = EntityModel.of(inventario, selfLink, allLink);
        if (inventario.getProducto() != null && inventario.getProducto().getId() != null) {
            Link productoLink = WebMvcLinkBuilder.linkTo(
                    WebMvcLinkBuilder.methodOn(ProductoController.class).obtenerProductoPorId(inventario.getProducto().getId()))
                    .withRel("producto");
            model.add(productoLink);
        }
        return model;
    }
}

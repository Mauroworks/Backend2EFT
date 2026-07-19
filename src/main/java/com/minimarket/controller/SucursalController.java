package com.minimarket.controller;

import com.minimarket.entity.Sucursal;
import com.minimarket.service.SucursalService;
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
@RequestMapping("/api/sucursales")
@Tag(name = "Sucursales", description = "Gestión de sucursales del minimarket y disponibilidad de productos")
@SecurityRequirement(name = "bearerAuth")
public class SucursalController {

    @Autowired
    private SucursalService sucursalService;

    @Operation(summary = "Obtener todas las sucursales",
            description = "Retorna la lista de sucursales disponibles con sus datos de contacto y enlaces de navegación")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sucursales obtenidas correctamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Sucursal.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Sin permisos para acceder a este recurso")
    })
    @GetMapping
    public CollectionModel<EntityModel<Sucursal>> listarSucursales() {
        List<Sucursal> sucursales = sucursalService.findAll();
        List<EntityModel<Sucursal>> recursos = sucursales.stream()
                .map(this::toEntityModel)
                .collect(Collectors.toList());
        Link selfLink = WebMvcLinkBuilder.linkTo(SucursalController.class).withSelfRel();
        return CollectionModel.of(recursos, selfLink);
    }

    @Operation(summary = "Obtener sucursal por ID",
            description = "Retorna una sucursal específica según su identificador con enlaces HATEOAS")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sucursal encontrada"),
            @ApiResponse(responseCode = "404", description = "Sucursal no encontrada"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Sucursal>> obtenerSucursalPorId(
            @Parameter(description = "ID de la sucursal a consultar", required = true, example = "1")
            @PathVariable Long id) {
        Sucursal sucursal = sucursalService.findById(id);
        if (sucursal != null) {
            return ResponseEntity.ok(toEntityModel(sucursal));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Registrar una nueva sucursal",
            description = "Crea una nueva sucursal en el sistema. Requiere rol de administrador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sucursal registrada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de la sucursal inválidos"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PostMapping
    public EntityModel<Sucursal> guardarSucursal(@RequestBody Sucursal sucursal) {
        Sucursal nueva = sucursalService.save(sucursal);
        return toEntityModel(nueva);
    }

    @Operation(summary = "Actualizar una sucursal",
            description = "Modifica los datos de una sucursal existente. Solo administradores pueden realizar esta operación.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sucursal actualizada"),
            @ApiResponse(responseCode = "404", description = "Sucursal no encontrada"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Sucursal>> actualizarSucursal(@PathVariable Long id, @RequestBody Sucursal sucursal) {
        Sucursal existente = sucursalService.findById(id);
        if (existente != null) {
            sucursal.setId(id);
            Sucursal actualizada = sucursalService.save(sucursal);
            return ResponseEntity.ok(toEntityModel(actualizada));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar una sucursal",
            description = "Elimina una sucursal del sistema por su ID. Operación restringida a administradores.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Sucursal eliminada"),
            @ApiResponse(responseCode = "404", description = "Sucursal no encontrada"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarSucursal(@PathVariable Long id) {
        Sucursal sucursal = sucursalService.findById(id);
        if (sucursal != null) {
            sucursalService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private EntityModel<Sucursal> toEntityModel(Sucursal sucursal) {
        Link selfLink = WebMvcLinkBuilder.linkTo(
                WebMvcLinkBuilder.methodOn(SucursalController.class).obtenerSucursalPorId(sucursal.getId())).withSelfRel();
        Link allLink = WebMvcLinkBuilder.linkTo(SucursalController.class).withRel("sucursales");
        EntityModel<Sucursal> model = EntityModel.of(sucursal, selfLink, allLink);
        Link productosLink = WebMvcLinkBuilder.linkTo(
                WebMvcLinkBuilder.methodOn(ProductoController.class).listarProductos())
                .withRel("productos-disponibles");
        model.add(productosLink);
        return model;
    }
}

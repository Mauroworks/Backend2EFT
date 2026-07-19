package com.minimarket.controller;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.service.DetalleVentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/api/detalle-ventas")
@Tag(name = "Detalle Ventas", description = "Desglose de productos, cantidades y precios dentro de cada transacción de venta")
@SecurityRequirement(name = "bearerAuth")
public class DetalleVentaController {

    @Autowired
    private DetalleVentaService detalleVentaService;

    @Operation(summary = "Consultar detalles de todas las ventas",
            description = "Retorna el desglose completo de productos incluidos en cada venta registrada con enlaces HATEOAS.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detalles de ventas obtenidos exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso restringido: se requiere rol ADMINISTRADOR o CAJERO")
    })
    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR', 'CAJERO')")
    @GetMapping
    public CollectionModel<EntityModel<DetalleVenta>> listarDetalleVentas() {
        List<DetalleVenta> detalles = detalleVentaService.findAll();
        List<EntityModel<DetalleVenta>> recursos = detalles.stream()
                .map(this::toEntityModel)
                .collect(Collectors.toList());
        Link selfLink = WebMvcLinkBuilder.linkTo(DetalleVentaController.class).withSelfRel();
        return CollectionModel.of(recursos, selfLink);
    }

    @Operation(summary = "Detalle de una línea de venta",
            description = "Obtiene la información de un detalle específico de una venta por su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detalle localizado correctamente"),
            @ApiResponse(responseCode = "404", description = "El detalle solicitado no fue encontrado"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso restringido: se requiere rol ADMINISTRADOR o CAJERO")
    })
    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR', 'CAJERO')")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<DetalleVenta>> obtenerDetalleVentaPorId(
            @Parameter(description = "Identificador del detalle de venta", required = true, example = "1")
            @PathVariable Long id) {
        DetalleVenta detalleVenta = detalleVentaService.findById(id);
        if (detalleVenta != null) {
            return ResponseEntity.ok(toEntityModel(detalleVenta));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Registrar un nuevo detalle de venta",
            description = "Agrega una línea de producto a una venta existente. Solo cajeros y administradores pueden realizar esta operación.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detalle registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Los datos del detalle son inconsistentes"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR o CAJERO")
    })
    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR', 'CAJERO')")
    @PostMapping
    public EntityModel<DetalleVenta> guardarDetalleVenta(@RequestBody DetalleVenta detalleVenta) {
        DetalleVenta nuevo = detalleVentaService.save(detalleVenta);
        return toEntityModel(nuevo);
    }

    @Operation(summary = "Modificar un detalle de venta",
            description = "Actualiza la cantidad o precio de una línea de producto dentro de una venta. Acceso exclusivo para administradores.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detalle actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "El detalle a modificar no existe"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<DetalleVenta>> actualizarDetalleVenta(@PathVariable Long id, @RequestBody DetalleVenta detalleVenta) {
        DetalleVenta existente = detalleVentaService.findById(id);
        if (existente != null) {
            detalleVenta.setId(id);
            return ResponseEntity.ok(toEntityModel(detalleVentaService.save(detalleVenta)));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar un detalle de venta",
            description = "Remueve una línea de producto de una venta. Solo administradores pueden ejecutar esta acción.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Detalle eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "El detalle indicado no fue hallado"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDetalleVenta(@PathVariable Long id) {
        DetalleVenta detalleVenta = detalleVentaService.findById(id);
        if (detalleVenta != null) {
            detalleVentaService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private EntityModel<DetalleVenta> toEntityModel(DetalleVenta detalleVenta) {
        Link selfLink = WebMvcLinkBuilder.linkTo(
                WebMvcLinkBuilder.methodOn(DetalleVentaController.class).obtenerDetalleVentaPorId(detalleVenta.getId())).withSelfRel();
        Link allLink = WebMvcLinkBuilder.linkTo(DetalleVentaController.class).withRel("detalle-ventas");
        EntityModel<DetalleVenta> model = EntityModel.of(detalleVenta, selfLink, allLink);
        if (detalleVenta.getProducto() != null && detalleVenta.getProducto().getId() != null) {
            Link productoLink = WebMvcLinkBuilder.linkTo(
                    WebMvcLinkBuilder.methodOn(ProductoController.class).obtenerProductoPorId(detalleVenta.getProducto().getId()))
                    .withRel("producto");
            model.add(productoLink);
        }
        if (detalleVenta.getVenta() != null && detalleVenta.getVenta().getId() != null) {
            Link ventaLink = WebMvcLinkBuilder.linkTo(
                    WebMvcLinkBuilder.methodOn(VentaController.class).obtenerVentaPorId(detalleVenta.getVenta().getId()))
                    .withRel("venta");
            model.add(ventaLink);
        }
        return model;
    }
}

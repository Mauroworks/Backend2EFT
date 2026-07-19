package com.minimarket.controller;

import com.minimarket.entity.Venta;
import com.minimarket.service.VentaService;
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
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Registro y consulta de transacciones de venta realizadas en el minimarket")
@SecurityRequirement(name = "bearerAuth")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Operation(summary = "Historial de ventas realizadas",
            description = "Retorna el registro completo de ventas efectuadas con sus enlaces de navegación. Acceso para cajeros y administradores.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Historial de ventas recuperado"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso restringido: se requiere rol ADMINISTRADOR o CAJERO")
    })
    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR', 'CAJERO')")
    @GetMapping
    public CollectionModel<EntityModel<Venta>> listarVentas() {
        List<Venta> ventas = ventaService.findAll();
        List<EntityModel<Venta>> recursos = ventas.stream()
                .map(this::toEntityModel)
                .collect(Collectors.toList());
        Link selfLink = WebMvcLinkBuilder.linkTo(VentaController.class).withSelfRel();
        return CollectionModel.of(recursos, selfLink);
    }

    @Operation(summary = "Detalle de una venta específica",
            description = "Obtiene la información de una transacción de venta por su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Venta localizada correctamente"),
            @ApiResponse(responseCode = "404", description = "La venta solicitada no fue encontrada"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso restringido: se requiere rol ADMINISTRADOR o CAJERO")
    })
    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR', 'CAJERO')")
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(
            @Parameter(description = "Identificador de la venta", required = true, example = "1")
            @PathVariable Long id) {
        Venta venta = ventaService.findById(id);
        if (venta != null) {
            return ResponseEntity.ok(toEntityModel(venta));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Registrar una nueva venta",
            description = "Crea una transacción de venta en el sistema. Solo cajeros y administradores pueden generar ventas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Venta registrada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de la venta inconsistentes"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR o CAJERO")
    })
    @PreAuthorize("hasAnyAuthority('ADMINISTRADOR', 'CAJERO')")
    @PostMapping
    public EntityModel<Venta> guardarVenta(@RequestBody Venta venta) {
        Venta nueva = ventaService.save(venta);
        return toEntityModel(nueva);
    }

    private EntityModel<Venta> toEntityModel(Venta venta) {
        Link selfLink = WebMvcLinkBuilder.linkTo(
                WebMvcLinkBuilder.methodOn(VentaController.class).obtenerVentaPorId(venta.getId())).withSelfRel();
        Link allLink = WebMvcLinkBuilder.linkTo(VentaController.class).withRel("ventas");
        EntityModel<Venta> model = EntityModel.of(venta, selfLink, allLink);
        if (venta.getUsuario() != null && venta.getUsuario().getId() != null) {
            Link usuarioLink = WebMvcLinkBuilder.linkTo(
                    WebMvcLinkBuilder.methodOn(UsuarioController.class).obtenerUsuarioPorId(venta.getUsuario().getId()))
                    .withRel("usuario-vendedor");
            model.add(usuarioLink);
        }
        return model;
    }
}

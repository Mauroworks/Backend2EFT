package com.minimarket.controller;

import com.minimarket.entity.Venta;
import com.minimarket.service.VentaService;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ventas")
@Tag(name = "Ventas", description = "Gestión de ventas realizadas")
@SecurityRequirement(name = "basicAuth")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @Operation(summary = "Listar todas las ventas")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de ventas obtenida"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @GetMapping
    public CollectionModel<EntityModel<Venta>> listarVentas() {
        List<Venta> ventas = ventaService.findAll();
        List<EntityModel<Venta>> recursos = ventas.stream()
                .map(this::toEntityModel)
                .collect(Collectors.toList());
        Link selfLink = WebMvcLinkBuilder.linkTo(VentaController.class).withSelfRel();
        return CollectionModel.of(recursos, selfLink);
    }

    @Operation(summary = "Obtener venta por ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Venta encontrada"),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(@PathVariable Long id) {
        Venta venta = ventaService.findById(id);
        if (venta != null) {
            return ResponseEntity.ok(toEntityModel(venta));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Crear una nueva venta",
            description = "Registra una nueva venta. Solo usuarios con rol ADMIN pueden generar ventas.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Venta creada"),
            @ApiResponse(responseCode = "400", description = "Datos de venta inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "No autorizado (se requiere rol ADMIN)")
    })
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
                    .withRel("usuario");
            model.add(usuarioLink);
        }
        return model;
    }
}

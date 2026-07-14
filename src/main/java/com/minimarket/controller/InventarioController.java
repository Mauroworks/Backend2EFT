package com.minimarket.controller;

import com.minimarket.entity.Inventario;
import com.minimarket.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/inventario")
@Tag(name = "Inventario", description = "Registro y consulta de movimientos de stock (entradas y salidas)")
@SecurityRequirement(name = "basicAuth")
public class InventarioController {

    @Autowired
    private InventarioService inventarioService;

    @Operation(summary = "Listar movimientos de inventario",
            description = "Retorna todos los movimientos registrados con enlaces HATEOAS")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de movimientos obtenida",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Inventario.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @GetMapping
    public CollectionModel<EntityModel<Inventario>> listarMovimientosDeInventario() {
        List<Inventario> movimientos = inventarioService.findAll();
        List<EntityModel<Inventario>> recursos = movimientos.stream()
                .map(this::toEntityModel)
                .collect(Collectors.toList());
        Link selfLink = WebMvcLinkBuilder.linkTo(InventarioController.class).withSelfRel();
        return CollectionModel.of(recursos, selfLink);
    }

    @Operation(summary = "Obtener movimiento por ID",
            description = "Retorna un movimiento de inventario específico según su ID con enlaces HATEOAS")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movimiento encontrado"),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Inventario>> obtenerMovimientoPorId(@PathVariable Long id) {
        Inventario inventario = inventarioService.findById(id);
        if (inventario != null) {
            return ResponseEntity.ok(toEntityModel(inventario));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Registrar movimiento de inventario",
            description = "Registra una entrada o salida de stock. Solo usuarios con rol ADMIN pueden registrar movimientos.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movimiento registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos del movimiento inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "No autorizado (se requiere rol ADMIN)")
    })
    @PostMapping
    public EntityModel<Inventario> registrarMovimiento(@RequestBody Inventario inventario) {
        Inventario nuevo = inventarioService.save(inventario);
        return toEntityModel(nuevo);
    }

    @Operation(summary = "Actualizar movimiento de inventario",
            description = "Actualiza los datos de un movimiento existente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movimiento actualizado"),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "No autorizado (se requiere rol ADMIN)")
    })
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

    @Operation(summary = "Eliminar movimiento de inventario",
            description = "Elimina un movimiento de inventario según su ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Movimiento eliminado"),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "No autorizado (se requiere rol ADMIN)")
    })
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

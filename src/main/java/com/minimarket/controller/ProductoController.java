package com.minimarket.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minimarket.entity.Producto;
import com.minimarket.service.ProductoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Gestión del catálogo de productos y disponibilidad por sucursal")
@SecurityRequirement(name = "bearerAuth")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Operation(summary = "Consultar catálogo completo de productos",
            description = "Obtiene la lista de todos los productos registrados en el sistema, incluyendo categoría y sucursal. Disponible para todos los usuarios autenticados.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Catálogo de productos recuperado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Producto.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente")
    })
    @GetMapping
    public CollectionModel<EntityModel<Producto>> listarProductos() {
        List<Producto> productos = productoService.findAll();
        List<EntityModel<Producto>> recursos = productos.stream()
                .map(this::toEntityModel)
                .collect(Collectors.toList());
        Link selfLink = WebMvcLinkBuilder.linkTo(ProductoController.class).withSelfRel();
        return CollectionModel.of(recursos, selfLink);
    }

    @Operation(summary = "Obtener detalle de un producto específico",
            description = "Retorna la información completa de un producto según su identificador, con enlaces de navegación HATEOAS.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto localizado correctamente"),
            @ApiResponse(responseCode = "404", description = "No se encontró el producto solicitado"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(
            @Parameter(description = "Identificador único del producto", required = true, example = "1")
            @PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto != null) {
            return ResponseEntity.ok(toEntityModel(producto));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Agregar un nuevo producto al catálogo",
            description = "Registra un producto nuevo en el sistema con su categoría y sucursal asignada. Requiere permisos de administrador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Parámetros del producto inconsistentes o incompletos"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PostMapping
    public EntityModel<Producto> guardarProducto(@RequestBody Producto producto) {
        Producto nuevo = productoService.save(producto);
        return toEntityModel(nuevo);
    }

    @Operation(summary = "Modificar datos de un producto existente",
            description = "Actualiza la información de un producto previamente registrado. Restringido a administradores del sistema.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "El producto indicado no existe en el sistema"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(@PathVariable Long id, @RequestBody Producto producto) {
        Producto productoExistente = productoService.findById(id);
        if (productoExistente != null) {
            producto.setId(id);
            Producto actualizado = productoService.save(producto);
            return ResponseEntity.ok(toEntityModel(actualizado));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Remover un producto del catálogo",
            description = "Elimina permanentemente un producto del sistema. Operación irrestricta a administradores.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Producto eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "El producto indicado no fue hallado"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Long id) {
        Producto producto = productoService.findById(id);
        if (producto != null) {
            productoService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private EntityModel<Producto> toEntityModel(Producto producto) {
        Link selfLink = WebMvcLinkBuilder.linkTo(
                WebMvcLinkBuilder.methodOn(ProductoController.class).obtenerProductoPorId(producto.getId())).withSelfRel();
        Link allLink = WebMvcLinkBuilder.linkTo(ProductoController.class).withRel("productos");
        EntityModel<Producto> model = EntityModel.of(producto, selfLink, allLink);
        if (producto.getCategoria() != null && producto.getCategoria().getId() != null) {
            Link categoriaLink = WebMvcLinkBuilder.linkTo(
                    WebMvcLinkBuilder.methodOn(CategoriaController.class).obtenerCategoriaPorId(producto.getCategoria().getId()))
                    .withRel("categoria");
            model.add(categoriaLink);
        }
        if (producto.getSucursal() != null && producto.getSucursal().getId() != null) {
            Link sucursalLink = WebMvcLinkBuilder.linkTo(
                    WebMvcLinkBuilder.methodOn(SucursalController.class).obtenerSucursalPorId(producto.getSucursal().getId()))
                    .withRel("sucursal");
            model.add(sucursalLink);
        }
        return model;
    }
}

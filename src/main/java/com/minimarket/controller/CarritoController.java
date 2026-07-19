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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minimarket.entity.Carrito;
import com.minimarket.service.CarritoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Operaciones del carrito de compras: agregar, modificar y eliminar productos para compra en línea")
@SecurityRequirement(name = "bearerAuth")
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    @Operation(summary = "Ver contenido del carrito de compras",
            description = "Retorna todos los productos actualmente en el carrito del usuario con sus cantidades y enlaces de navegación.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Carrito recuperado exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Carrito.class))),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente")
    })
    @GetMapping
    public CollectionModel<EntityModel<Carrito>> listarCarrito() {
        List<Carrito> items = carritoService.findAll();
        List<EntityModel<Carrito>> recursos = items.stream()
                .map(this::toEntityModel)
                .collect(Collectors.toList());
        Link selfLink = WebMvcLinkBuilder.linkTo(CarritoController.class).withSelfRel();
        return CollectionModel.of(recursos, selfLink);
    }

    @Operation(summary = "Detalle de un producto en el carrito",
            description = "Obtiene la información de un item específico dentro del carrito de compras.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item del carrito localizado"),
            @ApiResponse(responseCode = "404", description = "El item solicitado no se encuentra en el carrito"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Carrito>> obtenerCarritoPorId(
            @Parameter(description = "Identificador del item en el carrito", required = true, example = "1")
            @PathVariable Long id) {
        Carrito carrito = carritoService.findById(id);
        if (carrito != null) {
            return ResponseEntity.ok(toEntityModel(carrito));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Agregar un producto al carrito",
            description = "Añade un nuevo producto al carrito de compras con la cantidad especificada. Disponible para clientes y cajeros.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Producto añadido al carrito correctamente"),
            @ApiResponse(responseCode = "400", description = "Los datos del producto a agregar son inválidos"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente")
    })
    @PreAuthorize("hasAnyAuthority('CLIENTE', 'CAJERO')")
    @PostMapping
    public EntityModel<Carrito> agregarProductoAlCarrito(@RequestBody Carrito carrito) {
        Carrito nuevo = carritoService.save(carrito);
        return toEntityModel(nuevo);
    }

    @Operation(summary = "Modificar cantidad de un producto en el carrito",
            description = "Actualiza la cantidad u otras propiedades de un producto previamente agregado al carrito.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item del carrito actualizado"),
            @ApiResponse(responseCode = "404", description = "El item a modificar no existe en el carrito"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente")
    })
    @PreAuthorize("hasAnyAuthority('CLIENTE', 'CAJERO')")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Carrito>> actualizarCarrito(@PathVariable Long id, @RequestBody Carrito carrito) {
        Carrito existente = carritoService.findById(id);
        if (existente != null) {
            carrito.setId(id);
            Carrito actualizado = carritoService.save(carrito);
            return ResponseEntity.ok(toEntityModel(actualizado));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar un producto del carrito",
            description = "Remueve un producto del carrito de compras por su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Producto eliminado del carrito exitosamente"),
            @ApiResponse(responseCode = "404", description = "El producto no fue hallado en el carrito"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente")
    })
    @PreAuthorize("hasAnyAuthority('CLIENTE', 'CAJERO')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProductoDelCarrito(@PathVariable Long id) {
        Carrito carrito = carritoService.findById(id);
        if (carrito != null) {
            carritoService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private EntityModel<Carrito> toEntityModel(Carrito carrito) {
        Link selfLink = WebMvcLinkBuilder.linkTo(
                WebMvcLinkBuilder.methodOn(CarritoController.class).obtenerCarritoPorId(carrito.getId())).withSelfRel();
        Link allLink = WebMvcLinkBuilder.linkTo(CarritoController.class).withRel("carrito");
        EntityModel<Carrito> model = EntityModel.of(carrito, selfLink, allLink);
        if (carrito.getUsuario() != null && carrito.getUsuario().getId() != null) {
            Link usuarioLink = WebMvcLinkBuilder.linkTo(
                    WebMvcLinkBuilder.methodOn(UsuarioController.class).obtenerUsuarioPorId(carrito.getUsuario().getId()))
                    .withRel("usuario");
            model.add(usuarioLink);
        }
        if (carrito.getProducto() != null && carrito.getProducto().getId() != null) {
            Link productoLink = WebMvcLinkBuilder.linkTo(
                    WebMvcLinkBuilder.methodOn(ProductoController.class).obtenerProductoPorId(carrito.getProducto().getId()))
                    .withRel("producto");
            model.add(productoLink);
        }
        return model;
    }
}

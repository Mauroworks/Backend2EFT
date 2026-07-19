package com.minimarket.controller;

import com.minimarket.entity.Categoria;
import com.minimarket.service.CategoriaService;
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
@RequestMapping("/api/categorias")
@Tag(name = "Categorias", description = "Gestión de categorías de productos del minimarket")
@SecurityRequirement(name = "bearerAuth")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @Operation(summary = "Listar categorías de productos",
            description = "Obtiene todas las categorías disponibles en el catálogo del minimarket con sus enlaces de navegación.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categorías obtenidas exitosamente"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente")
    })
    @GetMapping
    public CollectionModel<EntityModel<Categoria>> listarCategorias() {
        List<Categoria> categorias = categoriaService.findAll();
        List<EntityModel<Categoria>> recursos = categorias.stream()
                .map(this::toEntityModel)
                .collect(Collectors.toList());
        Link selfLink = WebMvcLinkBuilder.linkTo(CategoriaController.class).withSelfRel();
        return CollectionModel.of(recursos, selfLink);
    }

    @Operation(summary = "Obtener categoría por ID",
            description = "Retorna el detalle de una categoría específica según su identificador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoría localizada correctamente"),
            @ApiResponse(responseCode = "404", description = "La categoría solicitada no existe"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Categoria>> obtenerCategoriaPorId(
            @Parameter(description = "Identificador de la categoría", required = true, example = "1")
            @PathVariable Long id) {
        Categoria categoria = categoriaService.findById(id);
        if (categoria != null) {
            return ResponseEntity.ok(toEntityModel(categoria));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Crear una nueva categoría",
            description = "Registra una categoría de producto en el catálogo. Solo administradores pueden realizar esta acción.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoría creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos de la categoría inconsistentes"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PostMapping
    public EntityModel<Categoria> guardarCategoria(@RequestBody Categoria categoria) {
        Categoria nuevo = categoriaService.save(categoria);
        return toEntityModel(nuevo);
    }

    @Operation(summary = "Actualizar una categoría existente",
            description = "Modifica los datos de una categoría previamente registrada. Requiere privilegios de administrador.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Categoría actualizada correctamente"),
            @ApiResponse(responseCode = "404", description = "La categoría a modificar no fue encontrada"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Categoria>> actualizarCategoria(@PathVariable Long id, @RequestBody Categoria categoria) {
        Categoria categoriaExistente = categoriaService.findById(id);
        if (categoriaExistente != null) {
            categoria.setId(id);
            return ResponseEntity.ok(toEntityModel(categoriaService.save(categoria)));
        }
        return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Eliminar una categoría",
            description = "Remueve una categoría del catálogo. Operación restringida a administradores.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Categoría eliminada exitosamente"),
            @ApiResponse(responseCode = "404", description = "La categoría indicada no existe"),
            @ApiResponse(responseCode = "401", description = "Token JWT inválido o ausente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado: se requiere rol ADMINISTRADOR")
    })
    @PreAuthorize("hasAuthority('ADMINISTRADOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id) {
        Categoria categoria = categoriaService.findById(id);
        if (categoria != null) {
            categoriaService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private EntityModel<Categoria> toEntityModel(Categoria categoria) {
        Link selfLink = WebMvcLinkBuilder.linkTo(
                WebMvcLinkBuilder.methodOn(CategoriaController.class).obtenerCategoriaPorId(categoria.getId())).withSelfRel();
        Link allLink = WebMvcLinkBuilder.linkTo(CategoriaController.class).withRel("categorias");
        EntityModel<Categoria> model = EntityModel.of(categoria, selfLink, allLink);
        Link productosLink = WebMvcLinkBuilder.linkTo(
                WebMvcLinkBuilder.methodOn(ProductoController.class).listarProductos())
                .withRel("productos-en-categoria");
        model.add(productosLink);
        return model;
    }
}

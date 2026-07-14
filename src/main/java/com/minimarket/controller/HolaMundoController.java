package com.minimarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Público", description = "Endpoints públicos sin autenticación")
public class HolaMundoController {

    @Operation(summary = "Endpoint de prueba",
            description = "Retorna un saludo público para verificar que la aplicación está funcionando")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Saludo generado exitosamente")
    })
    @GetMapping("/public/hola")
    public String holaMundo() {
        return "Hola Mundo!";
    }
}

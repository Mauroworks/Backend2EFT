package com.minimarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Público", description = "Endpoints accesibles sin autenticación para verificación del servicio")
public class HolaMundoController {

    @Operation(summary = "Verificación de disponibilidad del servicio",
            description = "Endpoint público que confirma que la API del minimarket está operativa y respondiendo correctamente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Servicio funcionando correctamente")
    })
    @GetMapping("/public/hola")
    public String holaMundo() {
        return "Hola Mundo! Minimarket API v2.0 - Servicio operativo";
    }
}

package ec.edu.monster.controller;

import ec.edu.monster.dto.*;
import ec.edu.monster.service.TransaccionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para transacciones bancarias: depósitos, retiros y transferencias.
 */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transacciones", description = "Endpoints para operaciones bancarias: depósitos, retiros y transferencias")
public class TransactionController {
    
    private final TransaccionService transaccionService;
    
    /**
     * POST /api/transactions/deposit - Realizar depósito
     */
    @Operation(
        summary = "Realizar depósito en cuenta",
        description = "Realiza un depósito de dinero en una cuenta bancaria. La cuenta se bloquea automáticamente durante la operación y se notifica a todos los cajeros."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Depósito realizado exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = TransaccionResponse.class))),
        @ApiResponse(responseCode = "400", description = "Error en validación (monto inválido, cuenta bloqueada, etc.)"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/deposit")
    public ResponseEntity<TransaccionResponse> realizarDeposito(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Datos del depósito a realizar",
                required = true,
                content = @Content(schema = @Schema(implementation = DepositoRequest.class))
            )
            @RequestBody DepositoRequest request) {
        try {
            TransaccionResponse response = transaccionService.realizarDeposito(request);
            if (response.isExito()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            TransaccionResponse errorResponse = new TransaccionResponse(
                false, "Error al procesar depósito: " + e.getMessage(), null, null
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * POST /api/transactions/withdraw - Realizar retiro
     */
    @Operation(
        summary = "Realizar retiro de cuenta",
        description = "Realiza un retiro de dinero de una cuenta bancaria. Requiere clave de la cuenta y valida saldo suficiente."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Retiro realizado exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = TransaccionResponse.class))),
        @ApiResponse(responseCode = "400", description = "Error: saldo insuficiente, clave incorrecta o cuenta bloqueada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/withdraw")
    public ResponseEntity<TransaccionResponse> realizarRetiro(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Datos del retiro a realizar",
                required = true,
                content = @Content(schema = @Schema(implementation = RetiroRequest.class))
            )
            @RequestBody RetiroRequest request) {
        try {
            TransaccionResponse response = transaccionService.realizarRetiro(request);
            if (response.isExito()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            TransaccionResponse errorResponse = new TransaccionResponse(
                false, "Error al procesar retiro: " + e.getMessage(), null, null
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * POST /api/transactions/transfer - Realizar transferencia
     */
    @Operation(
        summary = "Realizar transferencia entre cuentas",
        description = "Transfiere dinero de una cuenta origen a una cuenta destino. Ambas cuentas deben ser de la misma moneda."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transferencia realizada exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = TransaccionResponse.class))),
        @ApiResponse(responseCode = "400", description = "Error: saldo insuficiente, cuentas de diferente moneda, clave incorrecta, etc."),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/transfer")
    public ResponseEntity<TransaccionResponse> realizarTransferencia(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Datos de la transferencia a realizar",
                required = true,
                content = @Content(schema = @Schema(implementation = TransferenciaRequest.class))
            )
            @RequestBody TransferenciaRequest request) {
        try {
            TransaccionResponse response = transaccionService.realizarTransferencia(request);
            if (response.isExito()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            TransaccionResponse errorResponse = new TransaccionResponse(
                false, "Error al procesar transferencia: " + e.getMessage(), null, null
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}

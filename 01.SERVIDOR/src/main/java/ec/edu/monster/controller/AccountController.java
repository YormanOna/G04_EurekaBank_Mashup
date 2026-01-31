package ec.edu.monster.controller;

import ec.edu.monster.dto.CuentaDTO;
import ec.edu.monster.dto.MovimientoDTO;
import ec.edu.monster.service.CuentaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Controlador REST para gestión de cuentas bancarias.
 */
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Cuentas", description = "Endpoints para consulta y gestión de cuentas bancarias")
public class AccountController {
    
    private final CuentaService cuentaService;
    
    /**
     * GET /api/accounts - Listar todas las cuentas activas
     */
    @Operation(
        summary = "Listar todas las cuentas activas",
        description = "Obtiene una lista de todas las cuentas bancarias activas del sistema, incluyendo información de bloqueo en tiempo real"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de cuentas obtenida exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CuentaDTO.class)))
    })
    @GetMapping
    public ResponseEntity<List<CuentaDTO>> listarCuentas() {
        List<CuentaDTO> cuentas = cuentaService.obtenerTodasLasCuentas();
        return ResponseEntity.ok(cuentas);
    }
    
    /**
     * GET /api/accounts/{id} - Obtener cuenta específica
     */
    @Operation(
        summary = "Obtener cuenta específica",
        description = "Consulta los detalles completos de una cuenta bancaria por su código, incluyendo saldo y estado de bloqueo"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cuenta encontrada",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CuentaDTO.class))),
        @ApiResponse(responseCode = "404", description = "Cuenta no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<CuentaDTO> obtenerCuenta(
            @Parameter(description = "Código de la cuenta bancaria", example = "00000001")
            @PathVariable String id) {
        try {
            CuentaDTO cuenta = cuentaService.obtenerCuentaPorCodigo(id);
            return ResponseEntity.ok(cuenta);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * GET /api/accounts/{id}/transactions - Historial de transacciones
     */
    @Operation(
        summary = "Obtener historial de transacciones",
        description = "Consulta todas las transacciones (movimientos) realizadas en una cuenta bancaria, ordenadas de la más reciente a la más antigua"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Historial obtenido exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MovimientoDTO.class))),
        @ApiResponse(responseCode = "404", description = "Cuenta no encontrada")
    })
    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<MovimientoDTO>> obtenerHistorialTransacciones(
            @Parameter(description = "Código de la cuenta bancaria", example = "00000001")
            @PathVariable String id) {
        try {
            List<MovimientoDTO> movimientos = cuentaService.obtenerHistorialTransacciones(id);
            return ResponseEntity.ok(movimientos);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}

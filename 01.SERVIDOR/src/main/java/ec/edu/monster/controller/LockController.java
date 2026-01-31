package ec.edu.monster.controller;

import ec.edu.monster.dto.BloqueoRequest;
import ec.edu.monster.dto.BloqueoResponse;
import ec.edu.monster.service.AccountLockService;
import ec.edu.monster.service.WebSocketNotificationService;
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
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controlador REST para gestión de bloqueos de cuentas.
 */
@RestController
@RequestMapping("/api/locks")
@RequiredArgsConstructor
@Tag(name = "Bloqueos", description = "Endpoints para control de concurrencia mediante bloqueos de cuentas")
public class LockController {
    
    private final AccountLockService lockService;
    private final WebSocketNotificationService notificationService;
    
    /**
     * POST /api/locks/acquire - Adquirir bloqueo de cuenta
     */
    @Operation(
        summary = "Adquirir bloqueo de cuenta",
        description = "Intenta adquirir un bloqueo exclusivo sobre una cuenta bancaria. Solo un cajero puede tener el bloqueo a la vez. Notifica a todos los cajeros vía WebSocket."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Bloqueo adquirido exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = BloqueoResponse.class))),
        @ApiResponse(responseCode = "400", description = "La cuenta ya está bloqueada por otro cajero")
    })
    @PostMapping("/acquire")
    public ResponseEntity<BloqueoResponse> adquirirBloqueo(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Datos para adquirir el bloqueo",
                required = true,
                content = @Content(schema = @Schema(implementation = BloqueoRequest.class))
            )
            @RequestBody BloqueoRequest request) {
        boolean exito = lockService.acquireLock(request.getCodigoCuenta(), request.getCodigoEmpleado());
        
        if (exito) {
            // Notificar vía WebSocket a todos los cajeros
            notificationService.notificarBloqueoCuenta(request.getCodigoCuenta(), request.getCodigoEmpleado());
            
            BloqueoResponse response = new BloqueoResponse(
                true,
                "Bloqueo adquirido exitosamente",
                request.getCodigoCuenta(),
                true,
                request.getCodigoEmpleado()
            );
            return ResponseEntity.ok(response);
        } else {
            AccountLockService.LockInfo lockInfo = lockService.getLockInfo(request.getCodigoCuenta());
            BloqueoResponse response = new BloqueoResponse(
                false,
                "La cuenta ya está bloqueada por otro cajero",
                request.getCodigoCuenta(),
                true,
                lockInfo != null ? lockInfo.getCodigoEmpleado() : "DESCONOCIDO"
            );
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * POST /api/locks/release - Liberar bloqueo de cuenta
     */
    @Operation(
        summary = "Liberar bloqueo de cuenta",
        description = "Libera el bloqueo de una cuenta bancaria. Solo el cajero que adquirió el bloqueo puede liberarlo. Notifica a todos los cajeros vía WebSocket."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Bloqueo liberado exitosamente",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = BloqueoResponse.class))),
        @ApiResponse(responseCode = "400", description = "No se pudo liberar el bloqueo (no existe o pertenece a otro cajero)")
    })
    @PostMapping("/release")
    public ResponseEntity<BloqueoResponse> liberarBloqueo(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Datos para liberar el bloqueo",
                required = true,
                content = @Content(schema = @Schema(implementation = BloqueoRequest.class))
            )
            @RequestBody BloqueoRequest request) {
        boolean exito = lockService.releaseLock(request.getCodigoCuenta(), request.getCodigoEmpleado());
        
        if (exito) {
            // Notificar vía WebSocket a todos los cajeros
            notificationService.notificarDesbloqueCuenta(request.getCodigoCuenta(), request.getCodigoEmpleado());
            
            BloqueoResponse response = new BloqueoResponse(
                true,
                "Bloqueo liberado exitosamente",
                request.getCodigoCuenta(),
                false,
                null
            );
            return ResponseEntity.ok(response);
        } else {
            BloqueoResponse response = new BloqueoResponse(
                false,
                "No se pudo liberar el bloqueo. Verifique que sea el propietario del bloqueo",
                request.getCodigoCuenta(),
                lockService.isLocked(request.getCodigoCuenta()),
                null
            );
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * GET /api/locks - Obtener todos los bloqueos activos
     */
    @Operation(
        summary = "Listar todos los bloqueos activos",
        description = "Obtiene un mapa de todas las cuentas actualmente bloqueadas y el cajero que tiene cada bloqueo"
    )
    @ApiResponse(responseCode = "200", description = "Lista de bloqueos obtenida exitosamente")
    @GetMapping
    public ResponseEntity<Map<String, Object>> obtenerTodosLosBloqueos() {
        Map<String, String> bloqueos = lockService.getAllLocks().entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().getCodigoEmpleado()
            ));
        
        Map<String, Object> response = new HashMap<>();
        response.put("cantidad", bloqueos.size());
        response.put("bloqueos", bloqueos);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * GET /api/locks/{codigoCuenta} - Verificar estado de bloqueo de una cuenta
     */
    @Operation(
        summary = "Verificar estado de bloqueo",
        description = "Consulta si una cuenta específica está bloqueada y por qué cajero"
    )
    @ApiResponse(responseCode = "200", description = "Estado de bloqueo obtenido",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = BloqueoResponse.class)))
    @GetMapping("/{codigoCuenta}")
    public ResponseEntity<BloqueoResponse> verificarBloqueo(
            @Parameter(description = "Código de la cuenta a verificar", example = "00000001")
            @PathVariable String codigoCuenta) {
        boolean bloqueada = lockService.isLocked(codigoCuenta);
        AccountLockService.LockInfo lockInfo = lockService.getLockInfo(codigoCuenta);
        
        BloqueoResponse response = new BloqueoResponse(
            true,
            bloqueada ? "Cuenta bloqueada" : "Cuenta disponible",
            codigoCuenta,
            bloqueada,
            lockInfo != null ? lockInfo.getCodigoEmpleado() : null
        );
        
        return ResponseEntity.ok(response);
    }
}

package ec.edu.monster.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para health check y monitoreo del sistema.
 */
@RestController
@RequestMapping("/api")

@Tag(name = "Monitoreo", description = "Endpoints para verificación de estado del sistema")
public class HealthController {
    
    /**
     * GET /api/health - Health check del sistema
     */
    @Operation(
        summary = "Health check del sistema",
        description = "Verifica que el servidor está funcionando correctamente y retorna información básica del servicio"
    )
    @ApiResponse(responseCode = "200", description = "Sistema funcionando correctamente")
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now().toString());
        health.put("service", "EurekaBank Backend");
        health.put("version", "1.0.0");
        
        return ResponseEntity.ok(health);
    }
}

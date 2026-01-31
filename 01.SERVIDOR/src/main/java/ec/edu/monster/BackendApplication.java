package ec.edu.monster;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicación principal de EurekaBank Backend
 * 
 * ========================================
 * RUTAS DISPONIBLES EN LA API REST
 * ========================================
 * 
 * Base URL: http://localhost:8085
 * 
 * --- MONITOREO ---
 * GET    /api/health                              - Health check del sistema
 * 
 * --- CUENTAS (AccountController) ---
 * GET    /api/accounts                            - Listar todas las cuentas activas
 * GET    /api/accounts/{id}                       - Obtener cuenta específica por código
 * GET    /api/accounts/{id}/transactions          - Obtener historial de transacciones de una cuenta
 * 
 * --- TRANSACCIONES (TransactionController) ---
 * POST   /api/transactions/deposit                - Realizar depósito en cuenta
 *        Body: { codigoCuenta, monto, codigoEmpleado, referencia }
 * 
 * POST   /api/transactions/withdraw               - Realizar retiro de cuenta
 *        Body: { codigoCuenta, monto, codigoEmpleado, clave, referencia }
 * 
 * POST   /api/transactions/transfer               - Realizar transferencia entre cuentas
 *        Body: { cuentaOrigen, cuentaDestino, monto, codigoEmpleado, claveOrigen, referencia }
 * 
 * --- BLOQUEOS (LockController) ---
 * POST   /api/locks/acquire                       - Adquirir bloqueo exclusivo de cuenta
 *        Body: { codigoCuenta, codigoEmpleado }
 * 
 * POST   /api/locks/release                       - Liberar bloqueo de cuenta
 *        Body: { codigoCuenta, codigoEmpleado }
 * 
 * GET    /api/locks/status/{codigoCuenta}         - Consultar estado de bloqueo de una cuenta
 * 
 * GET    /api/locks/all                           - Listar todas las cuentas bloqueadas actualmente
 * 
 * --- WEBSOCKET ---
 * Endpoint: ws://localhost:8080/ws-notifications
 * Topic:    /topic/account-locks                  - Notificaciones de bloqueos/desbloqueos
 * 
 * --- DOCUMENTACIÓN API ---
 * Swagger UI: http://localhost:8085/swagger-ui.html
 * OpenAPI:    http://localhost:8085/v3/api-docs
 * 
 * ========================================
 */
@SpringBootApplication
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

}

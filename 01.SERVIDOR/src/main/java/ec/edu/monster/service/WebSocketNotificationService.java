package ec.edu.monster.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

/**
 * Servicio para enviar notificaciones en tiempo real vía WebSocket.
 * Notifica a todos los cajeros conectados sobre cambios en el estado de las cuentas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketNotificationService {
    
    private final SimpMessagingTemplate messagingTemplate;
    
    /**
     * Notifica que una cuenta ha sido bloqueada.
     */
    public void notificarBloqueoCuenta(String codigoCuenta, String codigoEmpleado) {
        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("tipo", "BLOQUEO");
        mensaje.put("codigoCuenta", codigoCuenta);
        mensaje.put("bloqueadaPor", codigoEmpleado);
        mensaje.put("timestamp", System.currentTimeMillis());
        
        messagingTemplate.convertAndSend("/topic/cuentas", (Object) mensaje);
        log.info("Notificación de bloqueo enviada para cuenta {} bloqueada por {}", codigoCuenta, codigoEmpleado);
    }
    
    /**
     * Notifica que una cuenta ha sido desbloqueada.
     */
    public void notificarDesbloqueCuenta(String codigoCuenta, String codigoEmpleado) {
        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("tipo", "DESBLOQUEO");
        mensaje.put("codigoCuenta", codigoCuenta);
        mensaje.put("desbloqueadaPor", codigoEmpleado);
        mensaje.put("timestamp", System.currentTimeMillis());
        
        messagingTemplate.convertAndSend("/topic/cuentas", (Object) mensaje);
        log.info("Notificación de desbloqueo enviada para cuenta {} desbloqueada por {}", codigoCuenta, codigoEmpleado);
    }
    
    /**
     * Notifica que una cuenta ha sido actualizada (transacción realizada).
     */
    public void notificarActualizacionCuenta(String codigoCuenta) {
        Map<String, Object> mensaje = new HashMap<>();
        mensaje.put("tipo", "ACTUALIZACION");
        mensaje.put("codigoCuenta", codigoCuenta);
        mensaje.put("timestamp", System.currentTimeMillis());
        
        messagingTemplate.convertAndSend("/topic/cuentas", (Object) mensaje);
        log.info("Notificación de actualización enviada para cuenta {}", codigoCuenta);
    }
}

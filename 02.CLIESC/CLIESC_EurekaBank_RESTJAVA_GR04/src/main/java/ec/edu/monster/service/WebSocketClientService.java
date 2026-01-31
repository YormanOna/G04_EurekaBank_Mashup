package ec.edu.monster.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.web.socket.client.WebSocketClient;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.util.function.Consumer;

/**
 * Cliente WebSocket para notificaciones en tiempo real
 */
public class WebSocketClientService {
    
    private static final String WS_URL = "ws://192.168.100.27:8085/ws-eureka/websocket";
    
    private WebSocketStompClient stompClient;
    private StompSession session;
    private Consumer<Boolean> onConnectionChange;
    private Consumer<String> onCuentaActualizada;
    private Consumer<NotificacionBloqueo> onCuentaBloqueada;
    private Consumer<String> onCuentaDesbloqueada;
    
    public WebSocketClientService() {
        WebSocketClient client = new StandardWebSocketClient();
        this.stompClient = new WebSocketStompClient(client);
        this.stompClient.setMessageConverter(new MappingJackson2MessageConverter());
    }
    
    public void conectar() {
        try {
            StompSessionHandler sessionHandler = new StompSessionHandlerAdapter() {
                @Override
                public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                    System.out.println("WebSocket conectado");
                    WebSocketClientService.this.session = session;
                    
                    if (onConnectionChange != null) {
                        onConnectionChange.accept(true);
                    }
                    
                    // Suscribirse al topic de cuentas
                    session.subscribe("/topic/cuentas", new StompFrameHandler() {
                        @Override
                        public Type getPayloadType(StompHeaders headers) {
                            return byte[].class;
                        }
                        
                        @Override
                        public void handleFrame(StompHeaders headers, Object payload) {
                            try {
                                String mensaje = new String((byte[]) payload);
                                System.out.println("Notificación recibida: " + mensaje);
                                if (mensaje != null && !mensaje.isEmpty()) {
                                    procesarNotificacion(mensaje);
                                }
                            } catch (Exception e) {
                                System.err.println("Error al procesar frame: " + e.getMessage());
                            }
                        }
                    });
                }
                
                @Override
                public void handleException(StompSession session, StompCommand command, StompHeaders headers, byte[] payload, Throwable exception) {
                    System.err.println("Error en WebSocket: " + exception.getMessage());
                }
                
                @Override
                public void handleTransportError(StompSession session, Throwable exception) {
                    System.err.println("Error de transporte WebSocket: " + exception.getMessage());
                    if (onConnectionChange != null) {
                        onConnectionChange.accept(false);
                    }
                }
            };
            
            stompClient.connectAsync(WS_URL, sessionHandler);
        } catch (Exception e) {
            System.err.println("Error al conectar WebSocket: " + e.getMessage());
            if (onConnectionChange != null) {
                onConnectionChange.accept(false);
            }
        }
    }
    
    public void desconectar() {
        if (session != null && session.isConnected()) {
            session.disconnect();
            session = null;
        }
        if (onConnectionChange != null) {
            onConnectionChange.accept(false);
        }
    }
    
    public boolean estaConectado() {
        return session != null && session.isConnected();
    }
    
    public void setOnConnectionChange(Consumer<Boolean> callback) {
        this.onConnectionChange = callback;
    }
    
    public void setOnCuentaActualizada(Consumer<String> callback) {
        this.onCuentaActualizada = callback;
    }
    
    public void setOnCuentaBloqueada(Consumer<NotificacionBloqueo> callback) {
        this.onCuentaBloqueada = callback;
    }
    
    public void setOnCuentaDesbloqueada(Consumer<String> callback) {
        this.onCuentaDesbloqueada = callback;
    }
    
    private void procesarNotificacion(String mensaje) {
        try {
            System.out.println("=== PROCESANDO NOTIFICACION ===");
            System.out.println("Mensaje raw: " + mensaje);
            
            JsonObject json = JsonParser.parseString(mensaje).getAsJsonObject();
            String tipo = json.has("tipo") ? json.get("tipo").getAsString() : "";
            
            System.out.println("Tipo detectado: " + tipo);
            
            switch (tipo) {
                case "BLOQUEO":
                    System.out.println(">>> BLOQUEO DETECTADO <<<");
                    if (onCuentaBloqueada != null) {
                        String codigoCuenta = json.get("codigoCuenta").getAsString();
                        String bloqueadaPor = json.get("bloqueadaPor").getAsString();
                        System.out.println("Cuenta: " + codigoCuenta + " bloqueada por: " + bloqueadaPor);
                        onCuentaBloqueada.accept(new NotificacionBloqueo(codigoCuenta, bloqueadaPor));
                    } else {
                        System.out.println("WARNING: onCuentaBloqueada callback es NULL");
                    }
                    break;
                    
                case "DESBLOQUEO":
                    System.out.println(">>> DESBLOQUEO DETECTADO <<<");
                    if (onCuentaDesbloqueada != null) {
                        String codigoCuenta = json.get("codigoCuenta").getAsString();
                        System.out.println("Cuenta: " + codigoCuenta + " desbloqueada");
                        onCuentaDesbloqueada.accept(codigoCuenta);
                    } else {
                        System.out.println("WARNING: onCuentaDesbloqueada callback es NULL");
                    }
                    break;
                    
                case "ACTUALIZACION":
                case "TRANSACCION":
                    System.out.println(">>> ACTUALIZACION DETECTADA <<<");
                    if (onCuentaActualizada != null) {
                        String codigoCuenta = json.get("codigoCuenta").getAsString();
                        System.out.println("Cuenta: " + codigoCuenta + " actualizada");
                        onCuentaActualizada.accept(codigoCuenta);
                    } else {
                        System.out.println("WARNING: onCuentaActualizada callback es NULL");
                    }
                    break;
                    
                default:
                    System.out.println("Tipo de notificación desconocido: " + tipo);
            }
        } catch (Exception e) {
            System.err.println("Error al procesar notificación: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Clase para representar una notificación de bloqueo
     */
    public static class NotificacionBloqueo {
        private final String codigoCuenta;
        private final String bloqueadaPor;
        
        public NotificacionBloqueo(String codigoCuenta, String bloqueadaPor) {
            this.codigoCuenta = codigoCuenta;
            this.bloqueadaPor = bloqueadaPor;
        }
        
        public String getCodigoCuenta() {
            return codigoCuenta;
        }
        
        public String getBloqueadaPor() {
            return bloqueadaPor;
        }
    }
}

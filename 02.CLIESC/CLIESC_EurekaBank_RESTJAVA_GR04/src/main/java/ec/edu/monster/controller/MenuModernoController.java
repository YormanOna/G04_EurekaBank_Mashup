package ec.edu.monster.controller;

import ec.edu.monster.model.Cuenta;
import ec.edu.monster.model.Movimiento;
import ec.edu.monster.model.OperacionCuentaResponse;
import ec.edu.monster.service.RestEurekaApiModerno;
import ec.edu.monster.service.WebSocketClientService;
import ec.edu.monster.view.MenuModernoView;

import javax.swing.*;
import java.util.List;

/**
 * Controlador para la vista moderna del menú
 */
public class MenuModernoController {
    
    private final MenuModernoView view;
    private final RestEurekaApiModerno api;
    private final WebSocketClientService webSocket;
    
    public MenuModernoController() {
        this.view = new MenuModernoView();
        this.api = new RestEurekaApiModerno();
        this.webSocket = new WebSocketClientService();
        
        setupCallbacks();
        setupWebSocket();
        cargarCuentasIniciales();
    }
    
    private void setupCallbacks() {
        // Cargar movimientos
        view.setOnCargarMovimientos(codigoCuenta -> {
            SwingWorker<List<Movimiento>, Void> worker = new SwingWorker<>() {
                @Override
                protected List<Movimiento> doInBackground() throws Exception {
                    return api.traerMovimientos(codigoCuenta);
                }
                
                @Override
                protected void done() {
                    try {
                        List<Movimiento> movimientos = get();
                        view.setMovimientos(movimientos);
                    } catch (Exception e) {
                        view.mostrarError("Error al cargar movimientos: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            };
            worker.execute();
        });
        
        // Depósito
        view.setOnDeposito((cuenta, monto, empleado) -> {
            view.mostrarCargando(true);
            SwingWorker<OperacionCuentaResponse, Void> worker = new SwingWorker<>() {
                @Override
                protected OperacionCuentaResponse doInBackground() throws Exception {
                    return api.realizarDeposito(cuenta, monto, empleado);
                }
                
                @Override
                protected void done() {
                    view.mostrarCargando(false);
                    try {
                        OperacionCuentaResponse response = get();
                        if (response != null && response.getEstado() == 1) {
                            view.mostrarExito(String.format("Depósito de $%.2f realizado exitosamente", monto));
                            view.actualizarSaldoCuenta(cuenta, response.getSaldo());
                            // Recargar movimientos
                            cargarMovimientos(cuenta);
                        } else {
                            view.mostrarError("Error al realizar el depósito");
                        }
                    } catch (Exception e) {
                        view.mostrarError("Error: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            };
            worker.execute();
        });
        
        // Retiro
        view.setOnRetiro((cuenta, monto, empleado) -> {
            view.mostrarCargando(true);
            SwingWorker<OperacionCuentaResponse, Void> worker = new SwingWorker<>() {
                @Override
                protected OperacionCuentaResponse doInBackground() throws Exception {
                    return api.realizarRetiro(cuenta, monto, empleado);
                }
                
                @Override
                protected void done() {
                    view.mostrarCargando(false);
                    try {
                        OperacionCuentaResponse response = get();
                        if (response != null && response.getEstado() == 1) {
                            view.mostrarExito(String.format("Retiro de $%.2f realizado exitosamente", monto));
                            view.actualizarSaldoCuenta(cuenta, response.getSaldo());
                            // Recargar movimientos
                            cargarMovimientos(cuenta);
                        } else {
                            view.mostrarError("Error al realizar el retiro. Verifique saldo suficiente.");
                        }
                    } catch (Exception e) {
                        view.mostrarError("Error: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            };
            worker.execute();
        });
        
        // Transferencia
        view.setOnTransferencia((origen, destino, monto, empleado) -> {
            view.mostrarCargando(true);
            SwingWorker<OperacionCuentaResponse, Void> worker = new SwingWorker<>() {
                @Override
                protected OperacionCuentaResponse doInBackground() throws Exception {
                    return api.realizarTransferencia(origen, destino, monto, empleado);
                }
                
                @Override
                protected void done() {
                    view.mostrarCargando(false);
                    try {
                        OperacionCuentaResponse response = get();
                        if (response != null && response.getEstado() == 1) {
                            view.mostrarExito(String.format("Transferencia de $%.2f realizada exitosamente", monto));
                            view.actualizarSaldoCuenta(origen, response.getSaldo());
                            // Recargar cuentas para actualizar saldo de destino
                            cargarCuentasIniciales();
                            // Recargar movimientos
                            cargarMovimientos(origen);
                        } else {
                            view.mostrarError("Error al realizar la transferencia");
                        }
                    } catch (Exception e) {
                        view.mostrarError("Error: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            };
            worker.execute();
        });
        
        // Cambiar cajero
        view.setOnCambiarCajero(codigoEmpleado -> {
            System.out.println("Cajero cambiado a: " + codigoEmpleado);
        });
        
        // Logout
        view.setOnLogout(() -> {
            int opcion = JOptionPane.showConfirmDialog(
                view, 
                "¿Está seguro que desea cerrar sesión?", 
                "Confirmar", 
                JOptionPane.YES_NO_OPTION
            );
            
            if (opcion == JOptionPane.YES_OPTION) {
                webSocket.desconectar();
                view.dispose();
                System.exit(0);
            }
        });
    }
    
    private void setupWebSocket() {
        System.out.println("=== CONFIGURANDO WEBSOCKET ===");
        
        // Callback de cambio de conexión
        webSocket.setOnConnectionChange(conectado -> {
            System.out.println("Cambio de conexión WebSocket: " + conectado);
            view.setConexionWebSocket(conectado);
        });
        
        // Callback de bloqueo de cuenta
        webSocket.setOnCuentaBloqueada(notificacion -> {
            System.out.println(">>> CALLBACK BLOQUEO INVOCADO <<<");
            System.out.println("Cuenta bloqueada: " + notificacion.getCodigoCuenta() + " por " + notificacion.getBloqueadaPor());
            SwingUtilities.invokeLater(() -> {
                view.marcarCuentaBloqueada(notificacion.getCodigoCuenta(), notificacion.getBloqueadaPor());
            });
        });
        
        // Callback de desbloqueo de cuenta
        webSocket.setOnCuentaDesbloqueada(codigoCuenta -> {
            System.out.println(">>> CALLBACK DESBLOQUEO INVOCADO <<<");
            System.out.println("Cuenta desbloqueada: " + codigoCuenta);
            SwingUtilities.invokeLater(() -> {
                view.marcarCuentaDisponible(codigoCuenta);
            });
        });
        
        // Callback de actualización de cuenta
        webSocket.setOnCuentaActualizada(codigoCuenta -> {
            System.out.println(">>> CALLBACK ACTUALIZACION INVOCADO <<<");
            System.out.println("Cuenta actualizada vía WebSocket: " + codigoCuenta);
            // Recargar cuentas para actualizar saldo
            cargarCuentasIniciales();
        });
        
        // Conectar WebSocket
        System.out.println("Iniciando conexión WebSocket...");
        webSocket.conectar();
    }
    
    private void cargarCuentasIniciales() {
        SwingWorker<List<Cuenta>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Cuenta> doInBackground() throws Exception {
                return api.obtenerCuentas();
            }
            
            @Override
            protected void done() {
                try {
                    List<Cuenta> cuentas = get();
                    view.setCuentas(cuentas);
                } catch (Exception e) {
                    view.mostrarError("Error al cargar cuentas: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
    
    private void cargarMovimientos(String codigoCuenta) {
        SwingWorker<List<Movimiento>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Movimiento> doInBackground() throws Exception {
                return api.traerMovimientos(codigoCuenta);
            }
            
            @Override
            protected void done() {
                try {
                    List<Movimiento> movimientos = get();
                    view.setMovimientos(movimientos);
                } catch (Exception e) {
                    view.mostrarError("Error al cargar movimientos: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }
    
    public void mostrar() {
        SwingUtilities.invokeLater(() -> {
            view.setVisible(true);
        });
    }
}

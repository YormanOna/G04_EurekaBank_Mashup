package ec.edu.monster.controller;

import ec.edu.monster.service.RestEurekaApiModerno;
import ec.edu.monster.view.LoginModernoView;

import javax.swing.*;

/**
 * Controlador de login moderno
 */
public class LoginModernoController {
    
    private final LoginModernoView view;
    private final RestEurekaApiModerno api;
    
    public LoginModernoController() {
        this.view = new LoginModernoView();
        this.api = new RestEurekaApiModerno();
        
        setupCallbacks();
    }
    
    private void setupCallbacks() {
        view.setOnLogin((usuario, password) -> {
            SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return api.validarIngreso(usuario, password);
                }
                
                @Override
                protected void done() {
                    try {
                        boolean exitoso = get();
                        
                        if (exitoso) {
                            // Login exitoso, abrir menú
                            view.dispose();
                            MenuModernoController menuController = new MenuModernoController();
                            menuController.mostrar();
                        } else {
                            // Login fallido
                            view.mostrarError("Usuario o contraseña incorrectos");
                        }
                    } catch (Exception e) {
                        view.mostrarError("Error de conexión: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            };
            worker.execute();
        });
    }
    
    public void mostrar() {
        SwingUtilities.invokeLater(() -> {
            view.setVisible(true);
        });
    }
}

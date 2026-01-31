package ec.edu.monster.cliesc_eurekabank_restjava_gr04;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import ec.edu.monster.controller.LoginModernoController;

public class CLIESC_EurekaBank_RESTJAVA_GR04 {

  public static void main(String[] args) {
    // Look & Feel (tema claro FlatLaf)
    FlatLightLaf.setup();
    // Ajustes globales suaves (bordes redondeados, foco, etc.)
    UIManager.put("Component.arc", 10);
    UIManager.put("Button.arc", 12);
    UIManager.put("TextComponent.arc", 8);
    UIManager.put("Component.focusWidth", 2);
    UIManager.put("ScrollBar.showButtons", false);
    UIManager.put("TitlePane.unifiedBackground", true);

    SwingUtilities.invokeLater(() -> {
      LoginModernoController loginController = new LoginModernoController();
      loginController.mostrar();
    });
  }
}

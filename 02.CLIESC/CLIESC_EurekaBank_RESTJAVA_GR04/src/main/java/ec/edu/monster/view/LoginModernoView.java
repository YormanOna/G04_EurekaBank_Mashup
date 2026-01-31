package ec.edu.monster.view;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.function.BiConsumer;

/**
 * Vista de login moderna - idéntica al cliente web
 */
public class LoginModernoView extends JFrame {
    
    private final JTextField txtUsuario;
    private final JPasswordField txtPassword;
    private final JButton btnLogin;
    private final JLabel lblError;
    
    private BiConsumer<String, String> onLogin;
    
    public LoginModernoView() {
        super("EurekaBank - Inicio de Sesión");
        
        txtUsuario = new JTextField(20);
        txtPassword = new JPasswordField(20);
        btnLogin = new JButton("Ingresar");
        lblError = new JLabel();
        
        initUI();
        setupListeners();
        
        setSize(650, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }
    
    private void initUI() {
        // Panel principal con fondo degradado oscuro y animación de puntos
        JPanel panelPrincipal = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Fondo degradado oscuro (estilo Monsters Inc)
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(26, 26, 46),
                    getWidth(), getHeight(), new Color(22, 33, 62)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Patrón de puntos
                g2d.setColor(new Color(255, 255, 255, 13));
                for (int y = 0; y < getHeight(); y += 30) {
                    for (int x = 0; x < getWidth(); x += 30) {
                        g2d.fillOval(x, y, 2, 2);
                    }
                }
                
                // Círculos flotantes estilo Sullivan
                g2d.setColor(new Color(93, 173, 226, 38));
                g2d.fillOval(50, 100, 100, 100);
                
                g2d.setColor(new Color(192, 0, 0, 38));
                g2d.fillOval(getWidth() - 200, getHeight() - 200, 150, 150);
                
                g2d.setColor(new Color(244, 208, 63, 38));
                g2d.fillOval(getWidth() - 100, 80, 80, 80);
            }
        };
        
        // Header con logo de LDU
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 20));
        header.setBackground(new Color(255, 255, 255, 250));
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 5, 0, new Color(192, 0, 0)),
            new EmptyBorder(10, 10, 10, 10)
        ));
        
        // Cargar y mostrar logo de LDU
        try {
            InputStream imgStream = getClass().getResourceAsStream("/img/logo-ldu.png");
            if (imgStream != null) {
                BufferedImage logoImg = ImageIO.read(imgStream);
                ImageIcon logoIcon = new ImageIcon(logoImg.getScaledInstance(70, 70, Image.SCALE_SMOOTH));
                JLabel lblLogo = new JLabel(logoIcon);
                header.add(lblLogo);
            }
        } catch (Exception e) {
            // Si falla, mostrar círculo rojo
            JPanel logoCircle = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    GradientPaint gp = new GradientPaint(0, 0, new Color(192, 0, 0), 0, 70, new Color(144, 0, 0));
                    g2d.setPaint(gp);
                    g2d.fillOval(0, 0, 70, 70);
                }
            };
            logoCircle.setPreferredSize(new Dimension(70, 70));
            logoCircle.setOpaque(false);
            header.add(logoCircle);
        }
        
        // Título del header
        JPanel panelTitulo = new JPanel();
        panelTitulo.setLayout(new BoxLayout(panelTitulo, BoxLayout.Y_AXIS));
        panelTitulo.setOpaque(false);
        
        JLabel lblTitulo = new JLabel("EurekaBank");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitulo.setForeground(new Color(192, 0, 0));
        
        JLabel lblSubtitulo = new JLabel("Tu banco, tu equipo.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(85, 85, 85));
        
        panelTitulo.add(lblTitulo);
        panelTitulo.add(lblSubtitulo);
        header.add(panelTitulo);
        
        // Card de login (centrado)
        JPanel containerCard = new JPanel(new GridBagLayout());
        containerCard.setOpaque(false);
        
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(255, 255, 255, 250));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(192, 0, 0, 51), 2),
            new EmptyBorder(40, 40, 40, 40)
        ));
        card.setMaximumSize(new Dimension(450, 500));
        
        // Icono de usuario circular (SVG rojo)
        JPanel iconoUsuario = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Círculo de fondo
                g2d.setColor(new Color(192, 0, 0));
                g2d.fillOval(10, 10, 60, 60);
                
                // Cabeza del usuario
                g2d.setColor(Color.WHITE);
                g2d.fillOval(30, 22, 20, 20);
                
                // Cuerpo del usuario
                g2d.fillRoundRect(25, 42, 30, 28, 15, 15);
            }
        };
        iconoUsuario.setPreferredSize(new Dimension(80, 80));
        iconoUsuario.setMaximumSize(new Dimension(80, 80));
        iconoUsuario.setOpaque(false);
        iconoUsuario.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        card.add(iconoUsuario);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Título "Ingreso al sistema"
        JLabel lblIngreso = new JLabel("Ingreso al sistema");
        lblIngreso.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblIngreso.setForeground(new Color(192, 0, 0));
        lblIngreso.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblIngreso);
        card.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Campo usuario con icono
        JPanel panelUsuario = new JPanel(new BorderLayout(10, 0));
        panelUsuario.setOpaque(false);
        panelUsuario.setMaximumSize(new Dimension(350, 50));
        
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtUsuario.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224), 2),
            new EmptyBorder(12, 50, 12, 12)
        ));
        
        // Icono de usuario (dentro del campo)
        JLabel iconUser = new JLabel("👤");
        iconUser.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        
        panelUsuario.add(txtUsuario, BorderLayout.CENTER);
        
        // Campo contraseña con icono
        JPanel panelPassword = new JPanel(new BorderLayout(10, 0));
        panelPassword.setOpaque(false);
        panelPassword.setMaximumSize(new Dimension(350, 50));
        
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224), 2),
            new EmptyBorder(12, 50, 12, 12)
        ));
        
        JLabel iconLock = new JLabel("🔒");
        iconLock.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        
        panelPassword.add(txtPassword, BorderLayout.CENTER);
        
        card.add(panelUsuario);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(panelPassword);
        card.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Botón de login (rojo estilo LDU)
        btnLogin.setText("INGRESAR");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnLogin.setBackground(new Color(192, 0, 0));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(350, 50));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        card.add(btnLogin);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Label de error
        lblError.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblError.setForeground(new Color(208, 0, 0));
        lblError.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblError.setVisible(false);
        
        card.add(lblError);
        
        // Agregar card al container
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(40, 0, 40, 0);
        containerCard.add(card, gbc);
        
        // Ensamblar todo (SIN FOOTER)
        panelPrincipal.add(header, BorderLayout.NORTH);
        panelPrincipal.add(containerCard, BorderLayout.CENTER);
        
        setContentPane(panelPrincipal);
    }
    
    private void setupListeners() {
        btnLogin.addActionListener(e -> intentarLogin());
        txtPassword.addActionListener(e -> intentarLogin());
        
        // Efecto hover en el botón
        btnLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(new Color(144, 0, 0));
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnLogin.setBackground(new Color(192, 0, 0));
            }
        });
    }
    
    private void intentarLogin() {
        String usuario = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if (usuario.isEmpty() || password.isEmpty()) {
            mostrarError("Por favor complete todos los campos");
            return;
        }
        
        if (onLogin != null) {
            btnLogin.setEnabled(false);
            btnLogin.setText("Verificando...");
            onLogin.accept(usuario, password);
        }
    }
    
    public void mostrarError(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            lblError.setText("⚠ " + mensaje);
            lblError.setVisible(true);
            btnLogin.setEnabled(true);
            btnLogin.setText("INGRESAR");
        });
    }
    
    public void limpiar() {
        SwingUtilities.invokeLater(() -> {
            txtUsuario.setText("");
            txtPassword.setText("");
            lblError.setVisible(false);
            btnLogin.setEnabled(true);
            btnLogin.setText("INGRESAR");
        });
    }
    
    public void setOnLogin(BiConsumer<String, String> callback) {
        this.onLogin = callback;
    }
}

package ec.edu.monster.view;

import com.formdev.flatlaf.FlatClientProperties;
import ec.edu.monster.model.Cuenta;
import ec.edu.monster.model.Movimiento;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * Vista moderna del menú principal estilo cliente web
 */
public class MenuModernoView extends JFrame {
    
    // Callbacks
    private Consumer<String> onCargarCuentas;
    private Consumer<String> onCargarMovimientos;
    private OperacionCallback onDeposito;
    private OperacionCallback onRetiro;
    private TransferenciaCallback onTransferencia;
    private Consumer<String> onCambiarCajero;
    private Runnable onLogout;
    
    // Componentes del header
    private final JComboBox<String> cboCajero;
    private final JLabel lblConexion;
    private final JButton btnLogout;
    
    // Panel de cuentas
    private final DefaultListModel<Cuenta> modelCuentas = new DefaultListModel<>();
    private final JList<Cuenta> listCuentas;
    private final JLabel lblCuentasCont;
    
    // Banner cuenta seleccionada
    private final JPanel panelBanner;
    private final JLabel lblBannerCodigo;
    private final JLabel lblBannerTitular;
    private final JLabel lblBannerSaldo;
    
    // Tabs de operaciones
    private final JTabbedPane tabsOperaciones;
    
    // Formularios de operaciones
    private final JComboBox<Cuenta> cboDepositoCuenta;
    private final JTextField txtDepositoMonto;
    
    private final JComboBox<Cuenta> cboRetiroCuenta;
    private final JTextField txtRetiroMonto;
    
    private final JComboBox<Cuenta> cboTransfOrigen;
    private final JComboBox<Cuenta> cboTransfDestino;
    private final JTextField txtTransfMonto;
    
    // Historial de movimientos
    private final DefaultListModel<Movimiento> modelMovimientos = new DefaultListModel<>();
    private final JList<Movimiento> listMovimientos;
    
    private Cuenta cuentaSeleccionada;
    private String codigoEmpleado = "0001"; // Cajero 1 por defecto
    
    public MenuModernoView() {
        super("EurekaBank - Sistema de Cajeros Automáticos");
        
        // Inicializar componentes
        cboCajero = new JComboBox<>(new String[]{
            "Cajero 1 (EMP0001)",
            "Cajero 2 (EMP0002)",
            "Cajero 3 (EMP0003)",
            "Cajero 4 (EMP0004)"
        });
        cboCajero.setSelectedIndex(0);
        
        lblConexion = new JLabel("● Desconectado");
        btnLogout = new JButton("Cerrar Sesión");
        
        listCuentas = new JList<>(modelCuentas);
        lblCuentasCont = new JLabel("0");
        
        panelBanner = new JPanel();
        lblBannerCodigo = new JLabel("--------");
        lblBannerTitular = new JLabel("--");
        lblBannerSaldo = new JLabel("S/ 0.00");
        
        tabsOperaciones = new JTabbedPane();
        
        cboDepositoCuenta = new JComboBox<>();
        txtDepositoMonto = new JTextField();
        
        cboRetiroCuenta = new JComboBox<>();
        txtRetiroMonto = new JTextField();
        
        cboTransfOrigen = new JComboBox<>();
        cboTransfDestino = new JComboBox<>();
        txtTransfMonto = new JTextField();
        
        listMovimientos = new JList<>(modelMovimientos);
        
        initUI();
        setupListeners();
        
        setSize(1400, 900);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
    
    private void initUI() {
        // Panel principal con fondo degradado
        JPanel panelPrincipal = new JPanel(new BorderLayout(0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(102, 126, 234),
                    0, getHeight(), new Color(118, 75, 162)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        setContentPane(panelPrincipal);
        
        // Header
        panelPrincipal.add(crearHeader(), BorderLayout.NORTH);
        
        // Contenido principal con scroll
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setLeftComponent(crearPanelCuentas());
        splitPane.setRightComponent(crearPanelDerecha());
        splitPane.setDividerLocation(350);
        splitPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        splitPane.setOpaque(false);
        
        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.setOpaque(false);
        panelCentral.add(crearBanner(), BorderLayout.NORTH);
        panelCentral.add(splitPane, BorderLayout.CENTER);
        
        // Envolver en JScrollPane para scroll vertical
        JScrollPane scrollPrincipal = new JScrollPane(panelCentral);
        scrollPrincipal.setBorder(null);
        scrollPrincipal.setOpaque(false);
        scrollPrincipal.getViewport().setOpaque(false);
        scrollPrincipal.getVerticalScrollBar().setUnitIncrement(16);
        
        panelPrincipal.add(scrollPrincipal, BorderLayout.CENTER);
    }
    
    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout(15, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(15, 30, 15, 30));
        
        // Logo y título
        JPanel panelIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panelIzq.setOpaque(false);
        
        JLabel lblLogo = new JLabel("\u2302"); // Símbolo de casa/banco
        lblLogo.setFont(new Font("Arial Unicode MS", Font.BOLD, 40));
        lblLogo.setForeground(new Color(102, 126, 234));
        
        JPanel panelTitulo = new JPanel(new GridLayout(2, 1, 0, 2));
        panelTitulo.setOpaque(false);
        JLabel lblTitulo = new JLabel("EurekaBank");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JLabel lblSubtitulo = new JLabel("Sistema de Cajeros Automáticos");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitulo.setForeground(new Color(107, 114, 128));
        panelTitulo.add(lblTitulo);
        panelTitulo.add(lblSubtitulo);
        
        panelIzq.add(lblLogo);
        panelIzq.add(panelTitulo);
        
        // Selector de cajero y conexión
        JPanel panelDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panelDer.setOpaque(false);
        
        cboCajero.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Seleccione cajero");
        lblConexion.setForeground(new Color(239, 68, 68));
        lblConexion.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        btnLogout.setBackground(new Color(239, 68, 68));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorderPainted(false);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        JLabel lblIconoCajero = new JLabel("\u25CF"); // Círculo
        lblIconoCajero.setFont(new Font("Arial", Font.BOLD, 12));
        lblIconoCajero.setForeground(new Color(102, 126, 234));
        panelDer.add(lblIconoCajero);
        panelDer.add(cboCajero);
        panelDer.add(lblConexion);
        panelDer.add(btnLogout);
        
        header.add(panelIzq, BorderLayout.WEST);
        header.add(panelDer, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel crearBanner() {
        panelBanner.setBackground(new Color(102, 126, 234));
        panelBanner.setBorder(new EmptyBorder(20, 30, 20, 30));
        panelBanner.setLayout(new BorderLayout(20, 0));
        panelBanner.setVisible(false); // Oculto hasta que se seleccione una cuenta
        
        JPanel panelInfo = new JPanel(new GridLayout(3, 1, 0, 5));
        panelInfo.setOpaque(false);
        
        JLabel lblTitulo = new JLabel("Cuenta Seleccionada");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        lblBannerCodigo.setForeground(Color.WHITE);
        lblBannerCodigo.setFont(new Font("Courier New", Font.BOLD, 32));
        
        lblBannerTitular.setForeground(Color.WHITE);
        lblBannerTitular.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        
        panelInfo.add(lblTitulo);
        panelInfo.add(lblBannerCodigo);
        panelInfo.add(lblBannerTitular);
        
        JPanel panelSaldo = new JPanel(new GridLayout(2, 1, 0, 5));
        panelSaldo.setOpaque(false);
        
        JLabel lblSaldoTit = new JLabel("Saldo Disponible");
        lblSaldoTit.setForeground(Color.WHITE);
        lblSaldoTit.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSaldoTit.setHorizontalAlignment(SwingConstants.RIGHT);
        
        lblBannerSaldo.setForeground(Color.WHITE);
        lblBannerSaldo.setFont(new Font("Segoe UI", Font.BOLD, 40));
        lblBannerSaldo.setHorizontalAlignment(SwingConstants.RIGHT);
        
        panelSaldo.add(lblSaldoTit);
        panelSaldo.add(lblBannerSaldo);
        
        panelBanner.add(panelInfo, BorderLayout.WEST);
        panelBanner.add(panelSaldo, BorderLayout.EAST);
        
        return panelBanner;
    }
    
    private JPanel crearPanelCuentas() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        
        JLabel lblTitulo = new JLabel("Cuentas Activas"); // Símbolo de menú
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JPanel panelBadge = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBadge.setOpaque(false);
        lblCuentasCont.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCuentasCont.setForeground(new Color(102, 126, 234));
        panelBadge.add(lblCuentasCont);
        
        header.add(lblTitulo, BorderLayout.WEST);
        header.add(panelBadge, BorderLayout.EAST);
        
        // Lista de cuentas
        listCuentas.setCellRenderer(new CuentaCellRenderer());
        listCuentas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listCuentas.setFixedCellHeight(80);
        
        JScrollPane scroll = new JScrollPane(listCuentas);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        
        panel.add(header, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelDerecha() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        JPanel panelOperaciones = crearPanelOperaciones();
        JPanel panelHistorial = crearPanelHistorial();
        
        // Usar JSplitPane para dividir el espacio de forma ajustable
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelOperaciones, panelHistorial);
        splitPane.setDividerLocation(450); // Posición inicial del divisor
        splitPane.setResizeWeight(0.5); // Distribución 50-50 al redimensionar
        splitPane.setOneTouchExpandable(true); // Botones para colapsar rápidamente
        splitPane.setBorder(null);
        
        panel.add(splitPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearPanelOperaciones() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel lblTitulo = new JLabel("Operaciones Bancarias");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        // Tabs con emojis nativos de Windows
        tabsOperaciones.addTab("📥 Depósito", crearFormDeposito());
        tabsOperaciones.addTab("📤 Retiro", crearFormRetiro());
        tabsOperaciones.addTab("💱 Transferencia", crearFormTransferencia());
        
        panel.add(lblTitulo, BorderLayout.NORTH);
        panel.add(tabsOperaciones, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel crearFormDeposito() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 12, 12, 12);
        
        // Cuenta
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblCuenta = new JLabel("Cuenta:");
        lblCuenta.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        panel.add(lblCuenta, gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        cboDepositoCuenta.setPreferredSize(new Dimension(250, 35));
        panel.add(cboDepositoCuenta, gbc);
        
        // Monto
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel lblMonto = new JLabel("Monto:");
        lblMonto.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        panel.add(lblMonto, gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtDepositoMonto.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "0.00");
        txtDepositoMonto.setPreferredSize(new Dimension(250, 35));
        panel.add(txtDepositoMonto, gbc);
        
        // Botón
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 12, 12, 12);
        JButton btnDepositar = new JButton("Realizar Depósito");
        btnDepositar.setBackground(new Color(16, 185, 129));
        btnDepositar.setForeground(Color.WHITE);
        btnDepositar.setFocusPainted(false);
        btnDepositar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnDepositar.setPreferredSize(new Dimension(200, 50));
        btnDepositar.addActionListener(e -> realizarDeposito());
        panel.add(btnDepositar, gbc);
        
        return panel;
    }
    
    private JPanel crearFormRetiro() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 12, 12, 12);
        
        // Cuenta
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblCuenta = new JLabel("Cuenta:");
        lblCuenta.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        panel.add(lblCuenta, gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        cboRetiroCuenta.setPreferredSize(new Dimension(250, 35));
        panel.add(cboRetiroCuenta, gbc);
        
        // Monto
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel lblMonto = new JLabel("Monto:");
        lblMonto.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        panel.add(lblMonto, gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtRetiroMonto.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "0.00");
        txtRetiroMonto.setPreferredSize(new Dimension(250, 35));
        panel.add(txtRetiroMonto, gbc);
        
        // Botón
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 12, 12, 12);
        JButton btnRetirar = new JButton("Realizar Retiro");
        btnRetirar.setBackground(new Color(239, 68, 68));
        btnRetirar.setForeground(Color.WHITE);
        btnRetirar.setFocusPainted(false);
        btnRetirar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnRetirar.setPreferredSize(new Dimension(200, 50));
        btnRetirar.addActionListener(e -> realizarRetiro());
        panel.add(btnRetirar, gbc);
        
        return panel;
    }
    
    private JPanel crearFormTransferencia() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 12, 12, 12);
        
        // Cuenta origen
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblOrigen = new JLabel("Origen:");
        lblOrigen.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        panel.add(lblOrigen, gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        cboTransfOrigen.setPreferredSize(new Dimension(250, 35));
        panel.add(cboTransfOrigen, gbc);
        
        // Cuenta destino
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel lblDestino = new JLabel("Destino:");
        lblDestino.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        panel.add(lblDestino, gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        cboTransfDestino.setPreferredSize(new Dimension(250, 35));
        panel.add(cboTransfDestino, gbc);
        
        // Monto
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel lblMonto = new JLabel("Monto:");
        lblMonto.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        panel.add(lblMonto, gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtTransfMonto.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "0.00");
        txtTransfMonto.setPreferredSize(new Dimension(250, 35));
        panel.add(txtTransfMonto, gbc);
        
        // Botón
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 12, 12, 12);
        JButton btnTransferir = new JButton("Realizar Transferencia");
        btnTransferir.setBackground(new Color(59, 130, 246));
        btnTransferir.setForeground(Color.WHITE);
        btnTransferir.setFocusPainted(false);
        btnTransferir.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnTransferir.setPreferredSize(new Dimension(200, 50));
        btnTransferir.addActionListener(e -> realizarTransferencia());
        panel.add(btnTransferir, gbc);
        
        return panel;
    }
    
    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel lblTitulo = new JLabel("Historial de Transacciones"); // Símbolo de historial
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        listMovimientos.setCellRenderer(new MovimientoCellRenderer());
        listMovimientos.setFixedCellHeight(60);
        
        JScrollPane scroll = new JScrollPane(listMovimientos);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235)));
        
        panel.add(lblTitulo, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void setupListeners() {
        // Cambio de cajero
        cboCajero.addActionListener(e -> {
            int idx = cboCajero.getSelectedIndex();
            String[] codigos = {"0001", "0002", "0003", "0004"};
            codigoEmpleado = codigos[idx];
            if (onCambiarCajero != null) {
                onCambiarCajero.accept(codigoEmpleado);
            }
        });
        
        // Logout
        btnLogout.addActionListener(e -> {
            if (onLogout != null) {
                onLogout.run();
            }
        });
        
        // Selección de cuenta
        listCuentas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Cuenta cuenta = listCuentas.getSelectedValue();
                if (cuenta != null) {
                    seleccionarCuenta(cuenta);
                    if (onCargarMovimientos != null) {
                        onCargarMovimientos.accept(cuenta.getCodigo());
                    }
                }
            }
        });
    }
    
    private void seleccionarCuenta(Cuenta cuenta) {
        this.cuentaSeleccionada = cuenta;
        
        // Actualizar banner
        lblBannerCodigo.setText(cuenta.getCodigo());
        lblBannerTitular.setText(cuenta.getTitular());
        lblBannerSaldo.setText(String.format("S/ %.2f", cuenta.getSaldo()));
        panelBanner.setVisible(true);
        
        // Actualizar combos
        cboDepositoCuenta.setSelectedItem(cuenta);
        cboRetiroCuenta.setSelectedItem(cuenta);
        cboTransfOrigen.setSelectedItem(cuenta);
    }
    
    private void realizarDeposito() {
        Cuenta cuenta = (Cuenta) cboDepositoCuenta.getSelectedItem();
        if (cuenta == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una cuenta", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            double monto = Double.parseDouble(txtDepositoMonto.getText().trim());
            if (monto <= 0) {
                JOptionPane.showMessageDialog(this, "El monto debe ser mayor a cero", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (onDeposito != null) {
                onDeposito.ejecutar(cuenta.getCodigo(), monto, codigoEmpleado);
            }
            
            txtDepositoMonto.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Monto inválido", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void realizarRetiro() {
        Cuenta cuenta = (Cuenta) cboRetiroCuenta.getSelectedItem();
        if (cuenta == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una cuenta", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            double monto = Double.parseDouble(txtRetiroMonto.getText().trim());
            if (monto <= 0) {
                JOptionPane.showMessageDialog(this, "El monto debe ser mayor a cero", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (onRetiro != null) {
                onRetiro.ejecutar(cuenta.getCodigo(), monto, codigoEmpleado);
            }
            
            txtRetiroMonto.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Monto inválido", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void realizarTransferencia() {
        Cuenta origen = (Cuenta) cboTransfOrigen.getSelectedItem();
        Cuenta destino = (Cuenta) cboTransfDestino.getSelectedItem();
        
        if (origen == null || destino == null) {
            JOptionPane.showMessageDialog(this, "Seleccione las cuentas", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (origen.getCodigo().equals(destino.getCodigo())) {
            JOptionPane.showMessageDialog(this, "Las cuentas deben ser diferentes", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            double monto = Double.parseDouble(txtTransfMonto.getText().trim());
            if (monto <= 0) {
                JOptionPane.showMessageDialog(this, "El monto debe ser mayor a cero", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (onTransferencia != null) {
                onTransferencia.ejecutar(origen.getCodigo(), destino.getCodigo(), monto, codigoEmpleado);
            }
            
            txtTransfMonto.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Monto inválido", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // API Pública
    public void setCuentas(List<Cuenta> cuentas) {
        SwingUtilities.invokeLater(() -> {
            modelCuentas.clear();
            cboDepositoCuenta.removeAllItems();
            cboRetiroCuenta.removeAllItems();
            cboTransfOrigen.removeAllItems();
            cboTransfDestino.removeAllItems();
            
            for (Cuenta c : cuentas) {
                modelCuentas.addElement(c);
                cboDepositoCuenta.addItem(c);
                cboRetiroCuenta.addItem(c);
                cboTransfOrigen.addItem(c);
                cboTransfDestino.addItem(c);
            }
            
            lblCuentasCont.setText(String.valueOf(cuentas.size()));
        });
    }
    
    public void setMovimientos(List<Movimiento> movimientos) {
        SwingUtilities.invokeLater(() -> {
            modelMovimientos.clear();
            for (Movimiento m : movimientos) {
                modelMovimientos.addElement(m);
            }
        });
    }
    
    public void setConexionWebSocket(boolean conectado) {
        SwingUtilities.invokeLater(() -> {
            if (conectado) {
                lblConexion.setText("● Conectado");
                lblConexion.setForeground(new Color(16, 185, 129));
            } else {
                lblConexion.setText("● Desconectado");
                lblConexion.setForeground(new Color(239, 68, 68));
            }
        });
    }
    
    public void mostrarExito(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, mensaje, "Operación exitosa", JOptionPane.INFORMATION_MESSAGE);
        });
    }
    
    public void mostrarCargando(boolean mostrar) {
        SwingUtilities.invokeLater(() -> {
            setCursor(mostrar ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
            tabsOperaciones.setEnabled(!mostrar);
        });
    }
    
    public void mostrarError(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        });
    }
    
    public void actualizarSaldoCuenta(String codigo, double nuevoSaldo) {
        SwingUtilities.invokeLater(() -> {
            // Actualizar en la lista
            for (int i = 0; i < modelCuentas.size(); i++) {
                Cuenta c = modelCuentas.getElementAt(i);
                if (c.getCodigo().equals(codigo)) {
                    c.setSaldo(nuevoSaldo);
                    modelCuentas.set(i, c);
                    break;
                }
            }
            
            // Actualizar banner si es la cuenta seleccionada
            if (cuentaSeleccionada != null && cuentaSeleccionada.getCodigo().equals(codigo)) {
                cuentaSeleccionada.setSaldo(nuevoSaldo);
                lblBannerSaldo.setText(String.format("S/ %.2f", nuevoSaldo));
            }
        });
    }
    
    // Setters de callbacks
    public void setOnCargarCuentas(Consumer<String> callback) {
        this.onCargarCuentas = callback;
    }
    
    public void setOnCargarMovimientos(Consumer<String> callback) {
        this.onCargarMovimientos = callback;
    }
    
    public void setOnDeposito(OperacionCallback callback) {
        this.onDeposito = callback;
    }
    
    public void setOnRetiro(OperacionCallback callback) {
        this.onRetiro = callback;
    }
    
    public void setOnTransferencia(TransferenciaCallback callback) {
        this.onTransferencia = callback;
    }
    
    public void setOnCambiarCajero(Consumer<String> callback) {
        this.onCambiarCajero = callback;
    }
    
    public void setOnLogout(Runnable callback) {
        this.onLogout = callback;
    }
    
    public void marcarCuentaBloqueada(String codigo, String bloqueadaPor) {
        System.out.println("=== MARCANDO CUENTA BLOQUEADA ===");
        System.out.println("Codigo: " + codigo);
        System.out.println("Bloqueada por: " + bloqueadaPor);
        System.out.println("Total cuentas en modelo: " + modelCuentas.size());
        
        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < modelCuentas.size(); i++) {
                Cuenta c = modelCuentas.getElementAt(i);
                System.out.println("Comparando con cuenta: " + c.getCodigo());
                if (c.getCodigo().equals(codigo)) {
                    System.out.println(">>> CUENTA ENCONTRADA! Marcando como bloqueada");
                    c.setBloqueada(true);
                    c.setBloqueadaPor(bloqueadaPor);
                    // Eliminar y volver a agregar para forzar actualización
                    modelCuentas.remove(i);
                    modelCuentas.add(i, c);
                    // Forzar renderizado completo
                    listCuentas.revalidate();
                    listCuentas.repaint();
                    System.out.println("Repintado ejecutado - Estado bloqueada: " + c.isBloqueada());
                    break;
                }
            }
        });
    }
    
    public void marcarCuentaDisponible(String codigo) {
        System.out.println("=== MARCANDO CUENTA DISPONIBLE ===");
        System.out.println("Codigo: " + codigo);
        
        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < modelCuentas.size(); i++) {
                Cuenta c = modelCuentas.getElementAt(i);
                if (c.getCodigo().equals(codigo)) {
                    System.out.println(">>> CUENTA ENCONTRADA! Marcando como disponible");
                    c.setBloqueada(false);
                    c.setBloqueadaPor(null);
                    // Eliminar y volver a agregar para forzar actualización
                    modelCuentas.remove(i);
                    modelCuentas.add(i, c);
                    // Forzar renderizado completo
                    listCuentas.revalidate();
                    listCuentas.repaint();
                    System.out.println("Repintado ejecutado - Estado bloqueada: " + c.isBloqueada());
                    break;
                }
            }
        });
    }
    
    // Interfaces funcionales
    @FunctionalInterface
    public interface OperacionCallback {
        void ejecutar(String cuenta, double monto, String empleado);
    }
    
    @FunctionalInterface
    public interface TransferenciaCallback {
        void ejecutar(String origen, String destino, double monto, String empleado);
    }
    
    // Renderer personalizado para cuentas
    private static class CuentaCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            if (value instanceof Cuenta) {
                Cuenta cuenta = (Cuenta) value;
                
                JPanel panel = new JPanel(new BorderLayout(10, 5));
                panel.setBorder(new EmptyBorder(10, 10, 10, 10));
                
                // Color según estado de la cuenta (bloqueada vs disponible)
                boolean activa = "ACTIVO".equalsIgnoreCase(cuenta.getEstado());
                boolean bloqueada = cuenta.isBloqueada();
                
                // Aplicar color de fondo según el estado (bloqueada tiene prioridad)
                if (bloqueada) {
                    panel.setBackground(new Color(252, 165, 165)); // Rojo intenso #fca5a5 para bloqueadas
                } else if (activa) {
                    panel.setBackground(new Color(220, 252, 231)); // Verde claro para disponibles
                } else {
                    panel.setBackground(new Color(254, 226, 226)); // Rojo claro para inactivas
                }
                
                // Si está seleccionada, agregar borde azul en lugar de cambiar el fondo
                if (isSelected) {
                    panel.setBorder(new CompoundBorder(
                        BorderFactory.createLineBorder(new Color(102, 126, 234), 3),
                        new EmptyBorder(7, 7, 7, 7)
                    ));
                } else {
                    panel.setBorder(new EmptyBorder(10, 10, 10, 10));
                }
                
                // Código de cuenta
                JLabel lblCodigo = new JLabel(cuenta.getCodigo());
                lblCodigo.setFont(new Font("Courier New", Font.BOLD, 16));
                
                // Titular
                JLabel lblTitular = new JLabel(cuenta.getTitular());
                lblTitular.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                lblTitular.setForeground(new Color(107, 114, 128));
                
                // Saldo y badge
                JPanel panelDer = new JPanel(new GridLayout(2, 1, 0, 5));
                panelDer.setOpaque(false);
                
                // Badge de estado
                String badgeText;
                Color badgeColor;
                if (bloqueada) {
                    badgeText = "\u2716 BLOQUEADA"; // ✖
                    badgeColor = new Color(220, 38, 38); // Rojo oscuro
                } else if (activa) {
                    badgeText = "\u2713 Disponible"; // ✓
                    badgeColor = new Color(16, 185, 129);
                } else {
                    badgeText = "\u2717 No disponible";
                    badgeColor = new Color(239, 68, 68);
                }
                
                JLabel lblBadge = new JLabel(badgeText);
                lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lblBadge.setForeground(badgeColor);
                lblBadge.setHorizontalAlignment(SwingConstants.RIGHT);
                
                panelDer.add(lblBadge);
                
                JLabel lblSaldo = new JLabel(String.format("S/ %.2f", cuenta.getSaldo()));
                lblSaldo.setFont(new Font("Segoe UI", Font.BOLD, 14));
                lblSaldo.setForeground(new Color(16, 185, 129));
                lblSaldo.setHorizontalAlignment(SwingConstants.RIGHT);
                
                panelDer.add(lblSaldo);
                
                JPanel panelIzq = new JPanel(new GridLayout(2, 1, 0, 2));
                panelIzq.setOpaque(false);
                panelIzq.add(lblCodigo);
                panelIzq.add(lblTitular);
                
                panel.add(panelIzq, BorderLayout.WEST);
                panel.add(panelDer, BorderLayout.EAST);
                
                return panel;
            }
            return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        }
    }
    
    // Renderer personalizado para movimientos
    private static class MovimientoCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            if (value instanceof Movimiento) {
                Movimiento mov = (Movimiento) value;
                
                JPanel panel = new JPanel(new BorderLayout(10, 2));
                panel.setBorder(new EmptyBorder(8, 10, 8, 10));
                
                boolean esIngreso = "INGRESO".equals(mov.getAccion());
                
                if (esIngreso) {
                    panel.setBackground(new Color(220, 252, 231));
                } else {
                    panel.setBackground(new Color(254, 226, 226));
                }
                
                // Tipo y fecha
                JLabel lblTipo = new JLabel(mov.getTipo());
                lblTipo.setFont(new Font("Segoe UI", Font.BOLD, 13));
                
                JLabel lblFecha = new JLabel(mov.getFecha());
                lblFecha.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                lblFecha.setForeground(new Color(107, 114, 128));
                
                // Importe
                String signo = esIngreso ? "+ " : "- ";
                JLabel lblImporte = new JLabel(signo + String.format("$%.2f", mov.getImporte()));
                lblImporte.setFont(new Font("Segoe UI", Font.BOLD, 14));
                lblImporte.setForeground(esIngreso ? new Color(16, 185, 129) : new Color(239, 68, 68));
                lblImporte.setHorizontalAlignment(SwingConstants.RIGHT);
                
                JPanel panelIzq = new JPanel(new GridLayout(2, 1, 0, 2));
                panelIzq.setOpaque(false);
                panelIzq.add(lblTipo);
                panelIzq.add(lblFecha);
                
                panel.add(panelIzq, BorderLayout.WEST);
                panel.add(lblImporte, BorderLayout.EAST);
                
                return panel;
            }
            return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        }
    }
}

package com.bibliotecadonbosco.ui.desktop.frames;

import com.bibliotecadonbosco.entities.Usuario;
import com.bibliotecadonbosco.services.*;
import com.bibliotecadonbosco.ui.desktop.panels.DashboardPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginFrame extends JFrame {
    private UsuarioService usuarioService;
    private DocumentoService documentoService;
    private PrestamoService prestamoService;
    private MoraService moraService;
    
    private JTextField txtCorreo;
    private JPasswordField txtContrasena;
    private JButton btnLogin;
    private JLabel lblMensaje;

    public LoginFrame(UsuarioService usuarioService, DocumentoService documentoService, 
                     PrestamoService prestamoService, MoraService moraService) {
        this.usuarioService = usuarioService;
        this.documentoService = documentoService;
        this.prestamoService = prestamoService;
        this.moraService = moraService;
        
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Sistema de Biblioteca - Colegio Don Bosco - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        // Panel principal
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(Color.WHITE);
        
        // Panel de título
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(Color.WHITE);
        JLabel lblTitle = new JLabel("📚 Biblioteca Don Bosco");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(new Color(0, 76, 153));
        titlePanel.add(lblTitle);
        
        // Panel de formulario
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), 
            "Iniciar Sesión"
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Correo
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Correo electrónico:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.gridwidth = 2;
        txtCorreo = new JTextField(20);
        formPanel.add(txtCorreo, gbc);
        
        // Contraseña
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 1;
        formPanel.add(new JLabel("Contraseña:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.gridwidth = 2;
        txtContrasena = new JPasswordField(20);
        formPanel.add(txtContrasena, gbc);
        
        // Botón de login
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.gridwidth = 1;
        btnLogin = new JButton("Iniciar Sesión");
        btnLogin.setBackground(new Color(0, 76, 153));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        formPanel.add(btnLogin, gbc);
        
        // Mensaje
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 3;
        lblMensaje = new JLabel(" ", JLabel.CENTER);
        lblMensaje.setForeground(Color.RED);
        formPanel.add(lblMensaje, gbc);
        
        // Credenciales por defecto (solo para desarrollo)
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblCredenciales = new JLabel("Admin: admin@bibliotecadonbosco.edu / admin123");
        lblCredenciales.setFont(new Font("Arial", Font.ITALIC, 10));
        lblCredenciales.setForeground(Color.GRAY);
        formPanel.add(lblCredenciales, gbc);
        
        // Agregar paneles
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        pack();
        setLocationRelativeTo(null); // Centrar en pantalla
        
        setupEventListeners();
    }

    private void setupEventListeners() {
        // Botón de login
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                realizarLogin();
            }
        });
        
        // Enter en campos de texto
        KeyAdapter enterKeyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    realizarLogin();
                }
            }
        };
        
        txtCorreo.addKeyListener(enterKeyListener);
        txtContrasena.addKeyListener(enterKeyListener);
    }

private void realizarLogin() {
    String correo = txtCorreo.getText().trim();
    String contrasena = new String(txtContrasena.getPassword());
    
    if (correo.isEmpty() || contrasena.isEmpty()) {
        lblMensaje.setText("Por favor, complete todos los campos");
        return;
    }
    
    try {
        // Autenticación directa temporal para probar
        if ("admin@bibliotecadonbosco.edu".equals(correo) && "admin123".equals(contrasena)) {
            lblMensaje.setText("✓ Autenticación exitosa (modo prueba)");
            
            // Crear usuario admin temporal
            Usuario usuarioTemp = new Usuario("Administrador", correo, contrasena, "ADMIN");
            usuarioService.autenticar(correo, contrasena); // Esto establecerá el usuario autenticado
            
            dispose();
            
            SwingUtilities.invokeLater(() -> {
                MainFrame mainFrame = new MainFrame(
                    usuarioService, documentoService, prestamoService, moraService
                );
                mainFrame.setVisible(true);
            });
        } else {
            lblMensaje.setText("✗ Credenciales incorrectas");
        }
        
    } catch (Exception ex) {
        lblMensaje.setText("✗ Error: " + ex.getMessage());
        ex.printStackTrace();
    }
}
}
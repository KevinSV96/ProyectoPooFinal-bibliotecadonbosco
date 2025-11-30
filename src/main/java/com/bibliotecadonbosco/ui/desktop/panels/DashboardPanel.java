package com.bibliotecadonbosco.ui.desktop.panels;

import com.bibliotecadonbosco.services.*;
import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private UsuarioService usuarioService;
    private DocumentoService documentoService;
    private PrestamoService prestamoService;
    private MoraService moraService;
    
    private JLabel lblUsuariosActivos;
    private JLabel lblDocumentosRegistrados;
    private JLabel lblPrestamosActivos;
    private JLabel lblMorasPendientes;

    public DashboardPanel(UsuarioService usuarioService, DocumentoService documentoService,
                         PrestamoService prestamoService, MoraService moraService) {
        this.usuarioService = usuarioService;
        this.documentoService = documentoService;
        this.prestamoService = prestamoService;
        this.moraService = moraService;
        
        initializeUI();
        actualizarDatos();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        
        // Panel de título
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(240, 240, 240));
        JLabel lblTitle = new JLabel("Dashboard - Resumen del Sistema");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        titlePanel.add(lblTitle);
        
        // Panel de estadísticas
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Crear tarjetas de estadísticas
        statsPanel.add(createStatCard("Usuarios Activos", "0", Color.BLUE));
        statsPanel.add(createStatCard("Documentos", "0", Color.GREEN));
        statsPanel.add(createStatCard("Préstamos Activos", "0", Color.ORANGE));
        statsPanel.add(createStatCard("Moras Pendientes", "$0.00", Color.RED));
        
        add(titlePanel, BorderLayout.NORTH);
        add(statsPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String titulo, String valor, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(Color.WHITE);
        
        JLabel lblTitulo = new JLabel(titulo, JLabel.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 14));
        
        JLabel lblValor = new JLabel(valor, JLabel.CENTER);
        lblValor.setFont(new Font("Arial", Font.BOLD, 24));
        lblValor.setForeground(color);
        
        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        
        return card;
    }

    public void actualizarDatos() {
        // Aquí actualizaremos los datos reales del sistema
        // Por ahora son valores de ejemplo
        SwingUtilities.invokeLater(() -> {
            // Esto se implementará cuando tengamos los componentes específicos
        });
    }
}
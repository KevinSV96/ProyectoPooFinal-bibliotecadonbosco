package com.bibliotecadonbosco.ui.desktop.frames;

import com.bibliotecadonbosco.services.*;
import com.bibliotecadonbosco.ui.desktop.panels.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {
    private UsuarioService usuarioService;
    private DocumentoService documentoService;
    private PrestamoService prestamoService;
    private MoraService moraService;
    
    private JTabbedPane tabbedPane;
    private DashboardPanel dashboardPanel;
    private UsuarioPanel usuarioPanel;
    private DocumentoPanel documentoPanel;
    private PrestamoPanel prestamoPanel;
    private MoraPanel moraPanel;

    public MainFrame(UsuarioService usuarioService, DocumentoService documentoService,
                    PrestamoService prestamoService, MoraService moraService) {
        this.usuarioService = usuarioService;
        this.documentoService = documentoService;
        this.prestamoService = prestamoService;
        this.moraService = moraService;
        
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Sistema de Biblioteca - Colegio Don Bosco");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Pantalla completa
        setMinimumSize(new Dimension(1024, 768));
        
        // Crear barra de menú
        createMenuBar();
        
        // Crear panel principal con pestañas
        tabbedPane = new JTabbedPane();
        
        // Crear paneles
        dashboardPanel = new DashboardPanel(usuarioService, documentoService, prestamoService, moraService);
        usuarioPanel = new UsuarioPanel(usuarioService);
        documentoPanel = new DocumentoPanel(documentoService);
        prestamoPanel = new PrestamoPanel(prestamoService, usuarioService, documentoService);
        moraPanel = new MoraPanel(moraService, usuarioService);
        
        // Agregar pestañas
        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("Usuarios", usuarioPanel);
        tabbedPane.addTab("Documentos", documentoPanel);
        tabbedPane.addTab("Préstamos", prestamoPanel);
        tabbedPane.addTab("Moras", moraPanel);
        
        add(tabbedPane);
        
        // Centrar ventana
        setLocationRelativeTo(null);
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // Menú Archivo
        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemActualizar = new JMenuItem("Actualizar Datos");
        JMenuItem itemSalir = new JMenuItem("Salir");
        
        itemActualizar.addActionListener(e -> actualizarDatos());
        itemSalir.addActionListener(e -> System.exit(0));
        
        menuArchivo.add(itemActualizar);
        menuArchivo.addSeparator();
        menuArchivo.add(itemSalir);
        
        // Menú Herramientas
        JMenu menuHerramientas = new JMenu("Herramientas");
        JMenuItem itemCalculadora = new JMenuItem("Calculadora de Moras");
        JMenuItem itemReportes = new JMenuItem("Generar Reportes");
        
        itemCalculadora.addActionListener(e -> abrirCalculadoraMora());
        itemReportes.addActionListener(e -> generarReportes());
        
        menuHerramientas.add(itemCalculadora);
        menuHerramientas.add(itemReportes);
        
        // Menú Ayuda
        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem itemAcercaDe = new JMenuItem("Acerca de");
        JMenuItem itemManual = new JMenuItem("Manual de Usuario");
        
        itemAcercaDe.addActionListener(e -> mostrarAcercaDe());
        itemManual.addActionListener(e -> abrirManual());
        
        menuAyuda.add(itemAcercaDe);
        menuAyuda.add(itemManual);
        
        // Agregar menús a la barra
        menuBar.add(menuArchivo);
        menuBar.add(menuHerramientas);
        menuBar.add(menuAyuda);
        
        setJMenuBar(menuBar);
    }

    private void actualizarDatos() {
        int respuesta = JOptionPane.showConfirmDialog(
            this,
            "¿Está seguro de que desea actualizar todos los datos?",
            "Actualizar Datos",
            JOptionPane.YES_NO_OPTION
        );
        
        if (respuesta == JOptionPane.YES_OPTION) {
            // Actualizar todos los paneles
            dashboardPanel.actualizarDatos();
            usuarioPanel.actualizarDatos();
            documentoPanel.actualizarDatos();
            prestamoPanel.actualizarDatos();
            moraPanel.actualizarDatos();
            
            JOptionPane.showMessageDialog(this, "Datos actualizados correctamente");
        }
    }

    private void abrirCalculadoraMora() {
        JOptionPane.showMessageDialog(this, 
            "Calculadora de Moras - Próximamente",
            "Calculadora",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void generarReportes() {
        JOptionPane.showMessageDialog(this,
            "Generador de Reportes - Próximamente",
            "Reportes",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarAcercaDe() {
        String mensaje = """
            <html>
            <center>
            <h2>Sistema de Biblioteca</h2>
            <h3>Colegio Don Bosco</h3>
            <p>Versión 1.0</p>
            <p>Desarrollado con Java Swing</p>
            <p>© 2024 - Todos los derechos reservados</p>
            </center>
            </html>
            """;
        
        JOptionPane.showMessageDialog(this, mensaje, "Acerca de", JOptionPane.INFORMATION_MESSAGE);
    }

    private void abrirManual() {
        JOptionPane.showMessageDialog(this,
            "Manual de Usuario - Próximamente",
            "Manual",
            JOptionPane.INFORMATION_MESSAGE);
    }
}
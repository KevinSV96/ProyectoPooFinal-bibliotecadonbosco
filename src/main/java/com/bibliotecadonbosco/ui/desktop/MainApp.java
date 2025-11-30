package com.bibliotecadonbosco.ui.desktop;
import com.bibliotecadonbosco.services.*;
import com.bibliotecadonbosco.ui.desktop.frames.LoginFrame;


public class MainApp {
    public static void main(String[] args) {
        // Configurar el Look and Feel del sistema
        try {
            javax.swing.UIManager.setLookAndFeel(
                javax.swing.UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Inicializar servicios
        UsuarioService usuarioService = new UsuarioService();
        DocumentoService documentoService = new DocumentoService();
        PrestamoService prestamoService = new PrestamoService();
        MoraService moraService = new MoraService(prestamoService, usuarioService);
        
        // Mostrar ventana de login
        java.awt.EventQueue.invokeLater(() -> {
            new LoginFrame(usuarioService, documentoService, prestamoService, moraService)
                .setVisible(true);
        });
    }
}
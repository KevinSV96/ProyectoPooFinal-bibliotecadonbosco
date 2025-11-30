package com.bibliotecadonbosco.ui.desktop.panels;

import com.bibliotecadonbosco.entities.Prestamo;
import com.bibliotecadonbosco.entities.Usuario;
import com.bibliotecadonbosco.entities.Configuracion;
import com.bibliotecadonbosco.services.MoraService;
import com.bibliotecadonbosco.services.UsuarioService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MoraPanel extends JPanel {
    private MoraService moraService;
    private UsuarioService usuarioService;
    
    private JTable tablaMoras;
    private DefaultTableModel modeloTablaMoras;
    private JTable tablaUsuariosConMora;
    private DefaultTableModel modeloTablaUsuariosConMora;
    
    private JButton btnCalcularMoras;
    private JButton btnMostrarReporte;
    private JButton btnRegistrarPago;
    private JButton btnActualizar;
    private JButton btnConfiguracion;
    private JButton btnBloquearUsuario;
    private JButton btnDesbloquearUsuario;
    
    private JTextField txtUsuarioPago;
    private JTextField txtMontoPago;
    private JButton btnBuscarUsuarioPago;
    
    private JLabel lblTotalMoraSistema;
    private JLabel lblUsuariosConMora;
    private JLabel lblPrestamosConMora;

    public MoraPanel(MoraService moraService, UsuarioService usuarioService) {
        this.moraService = moraService;
        this.usuarioService = usuarioService;
        initializeUI();
        actualizarDatos();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        
        // Panel de título
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(240, 240, 240));
        JLabel lblTitle = new JLabel("Gestion de Moras");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        titlePanel.add(lblTitle);
        
        // Panel principal con pestañas
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Pestaña de gestión de moras
        JPanel gestionPanel = crearPanelGestionMoras();
        tabbedPane.addTab("Gestion de Moras", gestionPanel);
        
        // Pestaña de registro de pagos
        JPanel pagosPanel = crearPanelRegistroPagos();
        tabbedPane.addTab("Registro de Pagos", pagosPanel);
        
        // Pestaña de configuración
        JPanel configPanel = crearPanelConfiguracion();
        tabbedPane.addTab("Configuracion", configPanel);
        
        // Agregar componentes al panel principal
        add(titlePanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        
        // Configurar eventos
        setupEventListeners();
    }

    private JPanel crearPanelGestionMoras() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Panel superior con controles y estadísticas
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // Panel de estadísticas
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Estadisticas del Sistema"));
        
        lblTotalMoraSistema = new JLabel("Total Mora: $0.00", JLabel.CENTER);
        lblUsuariosConMora = new JLabel("Usuarios con Mora: 0", JLabel.CENTER);
        lblPrestamosConMora = new JLabel("Prestamos con Mora: 0", JLabel.CENTER);
        
        // Estilizar las etiquetas de estadísticas
        Font statsFont = new Font("Arial", Font.BOLD, 14);
        lblTotalMoraSistema.setFont(statsFont);
        lblUsuariosConMora.setFont(statsFont);
        lblPrestamosConMora.setFont(statsFont);
        
        lblTotalMoraSistema.setForeground(Color.RED);
        lblUsuariosConMora.setForeground(Color.ORANGE);
        lblPrestamosConMora.setForeground(Color.BLUE);
        
        statsPanel.add(lblTotalMoraSistema);
        statsPanel.add(lblUsuariosConMora);
        statsPanel.add(lblPrestamosConMora);
        
        // Panel de botones de acción
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Acciones de Moras"));
        
        btnCalcularMoras = new JButton("Calcular Moras Automaticas");
        btnMostrarReporte = new JButton("Generar Reporte");
        btnActualizar = new JButton("Actualizar Lista");
        btnConfiguracion = new JButton("Configuracion");
        btnBloquearUsuario = new JButton("Bloquear Usuario");
        btnDesbloquearUsuario = new JButton("Desbloquear Usuario");
        
        // Colores para los botones
        btnCalcularMoras.setBackground(new Color(25, 118, 210));
        btnCalcularMoras.setForeground(Color.WHITE);
        btnMostrarReporte.setBackground(new Color(101, 31, 255));
        btnMostrarReporte.setForeground(Color.WHITE);
        btnConfiguracion.setBackground(new Color(123, 31, 162));
        btnConfiguracion.setForeground(Color.WHITE);
        btnBloquearUsuario.setBackground(new Color(198, 40, 40));
        btnBloquearUsuario.setForeground(Color.WHITE);
        btnDesbloquearUsuario.setBackground(new Color(46, 125, 50));
        btnDesbloquearUsuario.setForeground(Color.WHITE);
        
        buttonPanel.add(btnCalcularMoras);
        buttonPanel.add(btnMostrarReporte);
        buttonPanel.add(btnActualizar);
        buttonPanel.add(btnConfiguracion);
        buttonPanel.add(btnBloquearUsuario);
        buttonPanel.add(btnDesbloquearUsuario);
        
        topPanel.add(statsPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        
        // Panel de tablas (préstamos con mora y usuarios con mora)
        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        
        // Tabla de préstamos con mora
        modeloTablaMoras = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        modeloTablaMoras.addColumn("ID Prestamo");
        modeloTablaMoras.addColumn("Usuario");
        modeloTablaMoras.addColumn("Ejemplar");
        modeloTablaMoras.addColumn("Documento");
        modeloTablaMoras.addColumn("Dias Vencido");
        modeloTablaMoras.addColumn("Mora Acumulada");
        modeloTablaMoras.addColumn("Estado");
        
        tablaMoras = new JTable(modeloTablaMoras);
        tablaMoras.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaMoras.getTableHeader().setReorderingAllowed(false);
        
        tablaMoras.setRowHeight(25);
        tablaMoras.getColumnModel().getColumn(0).setPreferredWidth(80);  // ID Prestamo
        tablaMoras.getColumnModel().getColumn(1).setPreferredWidth(150); // Usuario
        tablaMoras.getColumnModel().getColumn(2).setPreferredWidth(100); // Ejemplar
        tablaMoras.getColumnModel().getColumn(3).setPreferredWidth(200); // Documento
        tablaMoras.getColumnModel().getColumn(4).setPreferredWidth(80);  // Dias Vencido
        tablaMoras.getColumnModel().getColumn(5).setPreferredWidth(100); // Mora Acumulada
        tablaMoras.getColumnModel().getColumn(6).setPreferredWidth(80);  // Estado
        
        JScrollPane scrollMoras = new JScrollPane(tablaMoras);
        scrollMoras.setBorder(BorderFactory.createTitledBorder("Prestamos con Mora Pendiente"));
        
        // Tabla de usuarios con mora
        modeloTablaUsuariosConMora = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        modeloTablaUsuariosConMora.addColumn("ID Usuario");
        modeloTablaUsuariosConMora.addColumn("Nombre");
        modeloTablaUsuariosConMora.addColumn("Correo");
        modeloTablaUsuariosConMora.addColumn("Tipo");
        modeloTablaUsuariosConMora.addColumn("Estado Cuenta");
        modeloTablaUsuariosConMora.addColumn("Total Mora");
        modeloTablaUsuariosConMora.addColumn("Prestamos con Mora");
        
        tablaUsuariosConMora = new JTable(modeloTablaUsuariosConMora);
        tablaUsuariosConMora.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaUsuariosConMora.getTableHeader().setReorderingAllowed(false);
        
        tablaUsuariosConMora.setRowHeight(25);
        tablaUsuariosConMora.getColumnModel().getColumn(0).setPreferredWidth(80);  // ID Usuario
        tablaUsuariosConMora.getColumnModel().getColumn(1).setPreferredWidth(150); // Nombre
        tablaUsuariosConMora.getColumnModel().getColumn(2).setPreferredWidth(150); // Correo
        tablaUsuariosConMora.getColumnModel().getColumn(3).setPreferredWidth(80);  // Tipo
        tablaUsuariosConMora.getColumnModel().getColumn(4).setPreferredWidth(100); // Estado Cuenta
        tablaUsuariosConMora.getColumnModel().getColumn(5).setPreferredWidth(100); // Total Mora
        tablaUsuariosConMora.getColumnModel().getColumn(6).setPreferredWidth(120); // Prestamos con Mora
        
        JScrollPane scrollUsuarios = new JScrollPane(tablaUsuariosConMora);
        scrollUsuarios.setBorder(BorderFactory.createTitledBorder("Usuarios con Mora Pendiente"));
        
        tablesPanel.add(scrollMoras);
        tablesPanel.add(scrollUsuarios);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(tablesPanel, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel crearPanelRegistroPagos() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Panel de búsqueda de usuario
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Buscar Usuario para Pago"));
        
        txtUsuarioPago = new JTextField(20);
        btnBuscarUsuarioPago = new JButton("Buscar Usuario");
        
        searchPanel.add(new JLabel("Correo del usuario:"));
        searchPanel.add(txtUsuarioPago);
        searchPanel.add(btnBuscarUsuarioPago);
        
        // Panel de información del usuario
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("Informacion del Usuario"));
        JLabel lblInfoUsuario = new JLabel("Busque un usuario para ver su informacion de mora");
        lblInfoUsuario.setHorizontalAlignment(JLabel.CENTER);
        infoPanel.add(lblInfoUsuario, BorderLayout.CENTER);
        
        // Panel de registro de pago
        JPanel pagoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pagoPanel.setBorder(BorderFactory.createTitledBorder("Registro de Pago"));
        
        txtMontoPago = new JTextField(10);
        btnRegistrarPago = new JButton("Registrar Pago");
        btnRegistrarPago.setBackground(new Color(46, 125, 50));
        btnRegistrarPago.setForeground(Color.WHITE);
        btnRegistrarPago.setEnabled(false);
        
        pagoPanel.add(new JLabel("Monto a pagar: $"));
        pagoPanel.add(txtMontoPago);
        pagoPanel.add(btnRegistrarPago);
        
        // Panel de historial (placeholder por ahora)
        JPanel historialPanel = new JPanel(new BorderLayout());
        historialPanel.setBorder(BorderFactory.createTitledBorder("Historial de Pagos Recientes"));
        JTextArea areaHistorial = new JTextArea(10, 50);
        areaHistorial.setEditable(false);
        areaHistorial.setText("El historial de pagos se mostrara aqui...");
        historialPanel.add(new JScrollPane(areaHistorial), BorderLayout.CENTER);
        
        // Combinar paneles
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.add(searchPanel);
        formPanel.add(infoPanel);
        formPanel.add(pagoPanel);
        
        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(historialPanel, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel crearPanelConfiguracion() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Panel de configuración existente
        JPanel configPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        configPanel.setBorder(BorderFactory.createTitledBorder("Configuracion del Sistema de Moras"));
        
        // Aquí irían los campos de configuración
        // Por ahora son placeholders
        configPanel.add(new JLabel("Mora Diaria:"));
        configPanel.add(new JLabel("$1.50"));
        
        configPanel.add(new JLabel("Dias de Gracia:"));
        configPanel.add(new JLabel("2 dias"));
        
        configPanel.add(new JLabel("Mora Maxima:"));
        configPanel.add(new JLabel("$50.00"));
        
        configPanel.add(new JLabel("Bloqueo Automatico:"));
        configPanel.add(new JLabel("Activado"));
        
        configPanel.add(new JLabel("Notificaciones:"));
        configPanel.add(new JLabel("Activado"));
        
        configPanel.add(new JLabel("Dias de Suspension:"));
        configPanel.add(new JLabel("30 dias"));
        
        // Panel de botones para configuración
        JPanel buttonPanel = new JPanel();
        JButton btnEditarConfig = new JButton("Editar Configuracion");
        JButton btnRestablecer = new JButton("Restablecer Valores por Defecto");
        
        buttonPanel.add(btnEditarConfig);
        buttonPanel.add(btnRestablecer);
        
        // Panel de información del sistema
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("Informacion del Sistema"));
        JTextArea areaInfo = new JTextArea(8, 50);
        areaInfo.setEditable(false);
        areaInfo.setText("Informacion del sistema de moras:\n\n" +
                        "- Las moras se calculan automaticamente cada vez que se ejecuta el calculo\n" +
                        "- Los usuarios son bloqueados automaticamente cuando tienen mora pendiente\n" +
                        "- Los pagos se aplican a los prestamos mas antiguos primero\n" +
                        "- El sistema notifica cuando se generan nuevas moras");
        infoPanel.add(new JScrollPane(areaInfo), BorderLayout.CENTER);
        
        panel.add(configPanel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(infoPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private void setupEventListeners() {
        btnCalcularMoras.addActionListener(e -> calcularMoras());
        btnMostrarReporte.addActionListener(e -> mostrarReporte());
        btnActualizar.addActionListener(e -> actualizarDatos());
        btnConfiguracion.addActionListener(e -> mostrarConfiguracion());
        btnBloquearUsuario.addActionListener(e -> bloquearUsuario());
        btnDesbloquearUsuario.addActionListener(e -> desbloquearUsuario());
        btnBuscarUsuarioPago.addActionListener(e -> buscarUsuarioParaPago());
        btnRegistrarPago.addActionListener(e -> registrarPago());
        
        // Doble click en tablas
        tablaMoras.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    mostrarDetallesPrestamo();
                }
            }
        });
        
        tablaUsuariosConMora.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    mostrarDetallesUsuario();
                }
            }
        });
    }

    private void calcularMoras() {
        try {
            int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Ejecutar calculo automatico de moras para todos los prestamos vencidos?",
                "Calcular Moras",
                JOptionPane.YES_NO_OPTION);
            
            if (confirmacion == JOptionPane.YES_OPTION) {
                moraService.calcularMoraParaTodosLosPrestamos();
                JOptionPane.showMessageDialog(this, 
                    "Calculo de moras completado", 
                    "Calculo de Moras", 
                    JOptionPane.INFORMATION_MESSAGE);
                actualizarDatos();
            }
            
        } catch (Exception ex) {
            mostrarError("Error al calcular moras: " + ex.getMessage());
        }
    }

    private void mostrarReporte() {
        try {
            moraService.generarReporteMoras();
            moraService.generarReporteTopMorosos();
        } catch (Exception ex) {
            mostrarError("Error al generar reporte: " + ex.getMessage());
        }
    }

    private void mostrarConfiguracion() {
        try {
            moraService.mostrarConfiguraciones();
            moraService.mostrarEstadisticas();
        } catch (Exception ex) {
            mostrarError("Error al mostrar configuracion: " + ex.getMessage());
        }
    }

    private void bloquearUsuario() {
        int selectedRow = tablaUsuariosConMora.getSelectedRow();
        if (selectedRow == -1) {
            mostrarAdvertencia("Seleccione un usuario de la tabla para bloquear");
            return;
        }
        
        int idUsuario = (Integer) modeloTablaUsuariosConMora.getValueAt(selectedRow, 0);
        String nombreUsuario = (String) modeloTablaUsuariosConMora.getValueAt(selectedRow, 1);
        
        try {
            Usuario usuario = usuarioService.buscarUsuarioPorId(idUsuario);
            if (usuario == null) {
                mostrarError("Usuario no encontrado");
                return;
            }
            
            int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Bloquear al usuario " + nombreUsuario + " por mora pendiente?",
                "Confirmar Bloqueo",
                JOptionPane.YES_NO_OPTION);
            
            if (confirmacion == JOptionPane.YES_OPTION) {
                boolean bloqueado = moraService.bloquearUsuarioPorMora(usuario);
                if (bloqueado) {
                    JOptionPane.showMessageDialog(this, 
                        "Usuario bloqueado exitosamente", 
                        "Bloqueo Exitoso", 
                        JOptionPane.INFORMATION_MESSAGE);
                    actualizarDatos();
                } else {
                    mostrarError("No se pudo bloquear el usuario");
                }
            }
            
        } catch (Exception ex) {
            mostrarError("Error al bloquear usuario: " + ex.getMessage());
        }
    }

    private void desbloquearUsuario() {
        int selectedRow = tablaUsuariosConMora.getSelectedRow();
        if (selectedRow == -1) {
            mostrarAdvertencia("Seleccione un usuario de la tabla para desbloquear");
            return;
        }
        
        int idUsuario = (Integer) modeloTablaUsuariosConMora.getValueAt(selectedRow, 0);
        String nombreUsuario = (String) modeloTablaUsuariosConMora.getValueAt(selectedRow, 1);
        String estadoCuenta = (String) modeloTablaUsuariosConMora.getValueAt(selectedRow, 4);
        
        if (!"BLOQUEADO".equals(estadoCuenta)) {
            mostrarAdvertencia("Este usuario no esta bloqueado");
            return;
        }
        
        try {
            Usuario usuario = usuarioService.buscarUsuarioPorId(idUsuario);
            if (usuario == null) {
                mostrarError("Usuario no encontrado");
                return;
            }
            
            // Verificar que no tenga mora pendiente
            double totalMora = moraService.calcularTotalMoraUsuario(usuario);
            if (totalMora > 0) {
                mostrarError("No se puede desbloquear el usuario. Aun tiene mora pendiente: $" + 
                           String.format("%.2f", totalMora));
                return;
            }
            
            int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Desbloquear al usuario " + nombreUsuario + "?",
                "Confirmar Desbloqueo",
                JOptionPane.YES_NO_OPTION);
            
            if (confirmacion == JOptionPane.YES_OPTION) {
                boolean desbloqueado = moraService.desbloquearUsuario(usuario);
                if (desbloqueado) {
                    JOptionPane.showMessageDialog(this, 
                        "Usuario desbloqueado exitosamente", 
                        "Desbloqueo Exitoso", 
                        JOptionPane.INFORMATION_MESSAGE);
                    actualizarDatos();
                } else {
                    mostrarError("No se pudo desbloquear el usuario");
                }
            }
            
        } catch (Exception ex) {
            mostrarError("Error al desbloquear usuario: " + ex.getMessage());
        }
    }

    private void buscarUsuarioParaPago() {
        String correo = txtUsuarioPago.getText().trim();
        if (correo.isEmpty()) {
            mostrarAdvertencia("Ingrese un correo de usuario");
            return;
        }
        
        try {
            Usuario usuario = usuarioService.buscarUsuarioPorCorreo(correo);
            if (usuario == null) {
                mostrarAdvertencia("No se encontro el usuario con correo: " + correo);
                return;
            }
            
            double totalMora = 0.0;
            try {
                totalMora = moraService.calcularTotalMoraUsuario(usuario);
            } catch (Exception e) {
                // Si el método no existe, calcular manualmente
                totalMora = calcularMoraUsuarioManual(usuario);
            }
            
            String mensaje = String.format(
                "<html><b>Usuario:</b> %s<br>" +
                "<b>Correo:</b> %s<br>" +
                "<b>Tipo:</b> %s<br>" +
                "<b>Estado:</b> %s<br>" +
                "<b>Total Mora Pendiente:</b> $%.2f</html>",
                usuario.getNombreCompleto(),
                usuario.getCorreo(),
                usuario.getTipoUsuario(),
                usuario.getEstadoCuenta(),
                totalMora
            );
            
            JOptionPane.showMessageDialog(this, mensaje,
                "Informacion de Mora del Usuario",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Habilitar botón de pago si hay mora
            btnRegistrarPago.setEnabled(totalMora > 0);
            
        } catch (Exception ex) {
            mostrarError("Error al buscar usuario: " + ex.getMessage());
        }
    }
    
    

    private double calcularMoraUsuarioManual(Usuario usuario) {
        // Método temporal para calcular mora manualmente
        // Esto debería reemplazarse cuando tengamos el método real en MoraService
        try {
            List<Prestamo> prestamosConMora = moraService.obtenerPrestamosConMora();
            return prestamosConMora.stream()
                .filter(p -> p.getUsuario().getIdUsuario() == usuario.getIdUsuario())
                .mapToDouble(Prestamo::getMoraAcumulada)
                .sum();
        } catch (Exception e) {
            return 0.0;
        }
    }

    private void registrarPago() {
        String correo = txtUsuarioPago.getText().trim();
        String montoStr = txtMontoPago.getText().trim();
        
        if (correo.isEmpty() || montoStr.isEmpty()) {
            mostrarAdvertencia("Complete todos los campos");
            return;
        }
        
        try {
            double monto = Double.parseDouble(montoStr);
            if (monto <= 0) {
                mostrarError("El monto debe ser mayor a cero");
                return;
            }
            
            Usuario usuario = usuarioService.buscarUsuarioPorCorreo(correo);
            if (usuario == null) {
                mostrarError("Usuario no encontrado");
                return;
            }
            
            double totalMora = calcularMoraUsuarioManual(usuario);
            if (monto > totalMora) {
                mostrarError("El monto excede la mora pendiente. Mora total: $" + 
                           String.format("%.2f", totalMora));
                return;
            }
            
            int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Registrar pago de $" + String.format("%.2f", monto) + 
                " para el usuario " + usuario.getNombreCompleto() + "?",
                "Confirmar Pago",
                JOptionPane.YES_NO_OPTION);
            
            if (confirmacion == JOptionPane.YES_OPTION) {
                double moraRestante = 0.0;
                try {
                    moraRestante = moraService.registrarPagoMora(usuario, monto);
                } catch (Exception e) {
                    // Si el método no existe, simular el pago
                    moraRestante = totalMora - monto;
                    JOptionPane.showMessageDialog(this, 
                        "Pago simulado - Mora restante: $" + String.format("%.2f", moraRestante),
                        "Pago Registrado (Simulado)", 
                        JOptionPane.INFORMATION_MESSAGE);
                }
                
                String mensaje = "Pago registrado exitosamente";
                if (moraRestante > 0) {
                    mensaje += "\nMora restante: $" + String.format("%.2f", moraRestante);
                } else {
                    mensaje += "\n¡Toda la mora ha sido saldada!";
                    // Desbloquear usuario automáticamente si estaba bloqueado
                    if ("BLOQUEADO".equals(usuario.getEstadoCuenta())) {
                        moraService.desbloquearUsuario(usuario);
                    }
                }
                
                JOptionPane.showMessageDialog(this, mensaje, 
                    "Pago Registrado", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Limpiar campos y actualizar datos
                txtUsuarioPago.setText("");
                txtMontoPago.setText("");
                btnRegistrarPago.setEnabled(false);
                actualizarDatos();
            }
            
        } catch (NumberFormatException ex) {
            mostrarError("El monto debe ser un numero valido");
        } catch (Exception ex) {
            mostrarError("Error al registrar pago: " + ex.getMessage());
        }
    }

    private void mostrarDetallesPrestamo() {
        int selectedRow = tablaMoras.getSelectedRow();
        if (selectedRow == -1) return;
        
        int idPrestamo = (Integer) modeloTablaMoras.getValueAt(selectedRow, 0);
        
        try {
            // Aquí necesitaríamos obtener el préstamo del servicio
            // Por ahora mostramos información básica de la tabla
            String usuario = (String) modeloTablaMoras.getValueAt(selectedRow, 1);
            String ejemplar = (String) modeloTablaMoras.getValueAt(selectedRow, 2);
            String documento = (String) modeloTablaMoras.getValueAt(selectedRow, 3);
            String diasVencido = modeloTablaMoras.getValueAt(selectedRow, 4).toString();
            String mora = (String) modeloTablaMoras.getValueAt(selectedRow, 5);
            String estado = (String) modeloTablaMoras.getValueAt(selectedRow, 6);
            
            String detalles = String.format(
                "<html><h3>Detalles del Prestamo con Mora #%d</h3>" +
                "<b>Usuario:</b> %s<br>" +
                "<b>Ejemplar:</b> %s<br>" +
                "<b>Documento:</b> %s<br>" +
                "<b>Dias Vencido:</b> %s<br>" +
                "<b>Mora Acumulada:</b> %s<br>" +
                "<b>Estado:</b> %s</html>",
                idPrestamo, usuario, ejemplar, documento, diasVencido, mora, estado
            );
            
            JOptionPane.showMessageDialog(this, detalles, 
                "Detalles del Prestamo con Mora", 
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (Exception ex) {
            mostrarError("Error al cargar detalles: " + ex.getMessage());
        }
    }

    private void mostrarDetallesUsuario() {
        int selectedRow = tablaUsuariosConMora.getSelectedRow();
        if (selectedRow == -1) return;
        
        int idUsuario = (Integer) modeloTablaUsuariosConMora.getValueAt(selectedRow, 0);
        
        try {
            Usuario usuario = usuarioService.buscarUsuarioPorId(idUsuario);
            if (usuario != null) {
                double totalMora = calcularMoraUsuarioManual(usuario);
                
                String detalles = String.format(
                    "<html><h3>Detalles del Usuario #%d</h3>" +
                    "<b>Nombre:</b> %s<br>" +
                    "<b>Correo:</b> %s<br>" +
                    "<b>Tipo:</b> %s<br>" +
                    "<b>Estado Cuenta:</b> %s<br>" +
                    "<b>Telefono:</b> %s<br>" +
                    "<b>Direccion:</b> %s<br>" +
                    "<b>Total Mora:</b> $%.2f<br>" +
                    "<b>Fecha Registro:</b> %s</html>",
                    usuario.getIdUsuario(),
                    usuario.getNombreCompleto(),
                    usuario.getCorreo(),
                    usuario.getTipoUsuario(),
                    usuario.getEstadoCuenta(),
                    usuario.getTelefono() != null ? usuario.getTelefono() : "N/A",
                    usuario.getDireccion() != null ? usuario.getDireccion() : "N/A",
                    totalMora,
                    usuario.getFechaRegistro()
                );
                
                JOptionPane.showMessageDialog(this, detalles, 
                    "Detalles del Usuario", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            mostrarError("Error al cargar detalles: " + ex.getMessage());
        }
    }

    public void actualizarDatos() {
        try {
            // Actualizar tabla de préstamos con mora
            List<Prestamo> prestamosConMora = moraService.obtenerPrestamosConMora();
            actualizarTablaMoras(prestamosConMora);
            
            // Actualizar tabla de usuarios con mora
            actualizarTablaUsuariosConMora();
            
            // Actualizar estadísticas
            actualizarEstadisticas(prestamosConMora);
            
        } catch (Exception ex) {
            mostrarError("Error al cargar datos de moras: " + ex.getMessage());
        }
    }

    private void actualizarTablaMoras(List<Prestamo> prestamos) {
        modeloTablaMoras.setRowCount(0);
        
        for (Prestamo p : prestamos) {
            long diasVencido = 0;
            try {
                diasVencido = p.calcularDiasVencido();
            } catch (Exception e) {
                diasVencido = 0;
            }
            
            Object[] fila = {
                p.getIdPrestamo(),
                p.getUsuario().getNombreCompleto(),
                p.getEjemplar().getCodigoEjemplar(),
                p.getEjemplar().getDocumento().getTitulo(),
                diasVencido,
                String.format("$%.2f", p.getMoraAcumulada()),
                p.getEstado()
            };
            modeloTablaMoras.addRow(fila);
        }
    }

    private void actualizarTablaUsuariosConMora() {
        modeloTablaUsuariosConMora.setRowCount(0);
        
        try {
            List<Prestamo> prestamosConMora = moraService.obtenerPrestamosConMora();
            
            // Agrupar por usuario
            java.util.Map<Usuario, java.util.List<Prestamo>> usuariosConMora = 
                prestamosConMora.stream()
                    .collect(java.util.stream.Collectors.groupingBy(Prestamo::getUsuario));
            
            for (java.util.Map.Entry<Usuario, java.util.List<Prestamo>> entry : usuariosConMora.entrySet()) {
                Usuario usuario = entry.getKey();
                List<Prestamo> prestamosUsuario = entry.getValue();
                double totalMora = prestamosUsuario.stream()
                    .mapToDouble(Prestamo::getMoraAcumulada)
                    .sum();
                
                Object[] fila = {
                    usuario.getIdUsuario(),
                    usuario.getNombreCompleto(),
                    usuario.getCorreo(),
                    usuario.getTipoUsuario(),
                    usuario.getEstadoCuenta(),
                    String.format("$%.2f", totalMora),
                    prestamosUsuario.size()
                };
                modeloTablaUsuariosConMora.addRow(fila);
            }
        } catch (Exception ex) {
            mostrarError("Error al actualizar tabla de usuarios: " + ex.getMessage());
        }
    }

    private void actualizarEstadisticas(List<Prestamo> prestamosConMora) {
        try {
            double totalMora = prestamosConMora.stream()
                .mapToDouble(Prestamo::getMoraAcumulada)
                .sum();
            
            long usuariosConMoraCount = prestamosConMora.stream()
                .map(Prestamo::getUsuario)
                .distinct()
                .count();
            
            lblTotalMoraSistema.setText("Total Mora: $" + String.format("%.2f", totalMora));
            lblUsuariosConMora.setText("Usuarios con Mora: " + usuariosConMoraCount);
            lblPrestamosConMora.setText("Prestamos con Mora: " + prestamosConMora.size());
            
        } catch (Exception ex) {
            System.err.println("Error al actualizar estadísticas: " + ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    private void mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Advertencia", JOptionPane.WARNING_MESSAGE);
    }
}
package com.bibliotecadonbosco.ui.desktop.panels;

import com.bibliotecadonbosco.entities.Usuario;
import com.bibliotecadonbosco.services.UsuarioService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.stream.Collectors;

public class UsuarioPanel extends JPanel {
    private UsuarioService usuarioService;
    
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;
    private JTextField txtBusqueda;
    private JButton btnBuscar;
    private JButton btnAgregar;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnActualizar;
    private JButton btnCambiarEstado;
    private JComboBox<String> cmbFiltroTipo;
    private JComboBox<String> cmbFiltroEstado;

    public UsuarioPanel(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
        initializeUI();
        actualizarDatos();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        
        // Panel de título
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(240, 240, 240));
        JLabel lblTitle = new JLabel("Gestion de Usuarios");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        titlePanel.add(lblTitle);
        
        // Panel superior con controles
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // Panel de búsqueda y filtros
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filtros y Busqueda"));
        
        txtBusqueda = new JTextField(15);
        btnBuscar = new JButton("Buscar");
        
        cmbFiltroTipo = new JComboBox<>(new String[]{"Todos", "ADMIN", "PROFESOR", "ALUMNO"});
        cmbFiltroEstado = new JComboBox<>(new String[]{"Todos", "ACTIVO", "BLOQUEADO", "INACTIVO"});
        
        filterPanel.add(new JLabel("Buscar:"));
        filterPanel.add(txtBusqueda);
        filterPanel.add(btnBuscar);
        filterPanel.add(new JLabel("Tipo:"));
        filterPanel.add(cmbFiltroTipo);
        filterPanel.add(new JLabel("Estado:"));
        filterPanel.add(cmbFiltroEstado);
        
        // Panel de botones de acción
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnAgregar = new JButton("Agregar Usuario");
        btnEditar = new JButton("Editar Usuario");
        btnEliminar = new JButton("Eliminar Usuario");
        btnCambiarEstado = new JButton("Cambiar Estado");
        btnActualizar = new JButton("Actualizar Lista");
        
        // Colores para los botones
        btnAgregar.setBackground(new Color(46, 125, 50));
        btnAgregar.setForeground(Color.WHITE);
        btnEditar.setBackground(new Color(25, 118, 210));
        btnEditar.setForeground(Color.WHITE);
        btnEliminar.setBackground(new Color(198, 40, 40));
        btnEliminar.setForeground(Color.WHITE);
        btnCambiarEstado.setBackground(new Color(245, 124, 0));
        btnCambiarEstado.setForeground(Color.WHITE);
        
        buttonPanel.add(btnAgregar);
        buttonPanel.add(btnEditar);
        buttonPanel.add(btnEliminar);
        buttonPanel.add(btnCambiarEstado);
        buttonPanel.add(btnActualizar);
        
        topPanel.add(filterPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Tabla de usuarios
        modeloTabla = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hacer la tabla no editable
            }
        };
        
        modeloTabla.addColumn("ID");
        modeloTabla.addColumn("Nombre Completo");
        modeloTabla.addColumn("Correo");
        modeloTabla.addColumn("Tipo Usuario");
        modeloTabla.addColumn("Estado");
        modeloTabla.addColumn("Telefono");
        modeloTabla.addColumn("Ultimo Acceso");
        modeloTabla.addColumn("Fecha Registro");
        
        tablaUsuarios = new JTable(modeloTabla);
        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaUsuarios.getTableHeader().setReorderingAllowed(false);
        
        // Mejorar la visualización de la tabla
        tablaUsuarios.setRowHeight(25);
        tablaUsuarios.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        tablaUsuarios.getColumnModel().getColumn(1).setPreferredWidth(200); // Nombre
        tablaUsuarios.getColumnModel().getColumn(2).setPreferredWidth(150); // Correo
        tablaUsuarios.getColumnModel().getColumn(3).setPreferredWidth(80);  // Tipo
        tablaUsuarios.getColumnModel().getColumn(4).setPreferredWidth(80);  // Estado
        
        JScrollPane scrollPane = new JScrollPane(tablaUsuarios);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Lista de Usuarios"));
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        // Panel de estadísticas
        JPanel statsPanel = crearPanelEstadisticas();
        
        // Agregar componentes al panel principal
        add(titlePanel, BorderLayout.NORTH);
        add(topPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);
        add(statsPanel, BorderLayout.EAST);
        
        // Configurar eventos
        setupEventListeners();
    }

    private JPanel crearPanelEstadisticas() {
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Estadisticas"));
        statsPanel.setPreferredSize(new Dimension(200, 150));
        
        // Aquí se agregarán las estadísticas dinámicamente
        // Por ahora es un placeholder
        
        return statsPanel;
    }

    private void setupEventListeners() {
        btnBuscar.addActionListener(e -> buscarUsuarios());
        btnAgregar.addActionListener(e -> agregarUsuario());
        btnEditar.addActionListener(e -> editarUsuario());
        btnEliminar.addActionListener(e -> eliminarUsuario());
        btnCambiarEstado.addActionListener(e -> cambiarEstadoUsuario());
        btnActualizar.addActionListener(e -> actualizarDatos());
        
        // Doble click en la tabla para editar
        tablaUsuarios.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    editarUsuario();
                }
            }
        });
        
        // Filtros automáticos al cambiar combobox
        cmbFiltroTipo.addActionListener(e -> aplicarFiltros());
        cmbFiltroEstado.addActionListener(e -> aplicarFiltros());
    }

    private void buscarUsuarios() {
        String busqueda = txtBusqueda.getText().trim();
        if (busqueda.isEmpty()) {
            actualizarDatos();
        } else {
            try {
                List<Usuario> usuarios = usuarioService.buscarUsuariosPorNombre(busqueda);
                actualizarTabla(usuarios);
            } catch (Exception ex) {
                mostrarError("Error al buscar usuarios: " + ex.getMessage());
            }
        }
    }

private void aplicarFiltros() {
    try {
        String filtroTipo = (String) cmbFiltroTipo.getSelectedItem();
        String filtroEstado = (String) cmbFiltroEstado.getSelectedItem();
        String textoBusqueda = txtBusqueda.getText().trim().toLowerCase();
        
        System.out.println("🔍 Aplicando filtros - Tipo: " + filtroTipo + ", Estado: " + filtroEstado + ", Texto: " + textoBusqueda);
        
        List<Usuario> usuariosFiltrados = usuarioService.obtenerTodosLosUsuarios();
        
        // Aplicar filtros con verificación de nulos
        usuariosFiltrados = usuariosFiltrados.stream()
            .filter(u -> {
                if (u == null) {
                    System.err.println("⚠️ Usuario nulo encontrado durante filtrado");
                    return false;
                }
                return true;
            })
            .filter(u -> filtroTipo.equals("Todos") || (u.getTipoUsuario() != null && u.getTipoUsuario().equals(filtroTipo)))
            .filter(u -> filtroEstado.equals("Todos") || (u.getEstadoCuenta() != null && u.getEstadoCuenta().equals(filtroEstado)))
            .filter(u -> textoBusqueda.isEmpty() || 
                (u.getNombreCompleto() != null && u.getNombreCompleto().toLowerCase().contains(textoBusqueda)) ||
                (u.getCorreo() != null && u.getCorreo().toLowerCase().contains(textoBusqueda)))
            .collect(Collectors.toList());
        
        System.out.println("📊 Usuarios después de filtrar: " + usuariosFiltrados.size());
        actualizarTabla(usuariosFiltrados); // ← Esto es lo importante
        
    } catch (Exception ex) {
        System.err.println("❌ Error al aplicar filtros: " + ex.getMessage());
        ex.printStackTrace();
        mostrarError("Error al aplicar filtros: " + ex.getMessage());
    }
}

    private void agregarUsuario() {
        JDialog dialog = new JDialog();
        dialog.setTitle("Agregar Nuevo Usuario");
        dialog.setModal(true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);
        
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField txtNombre = new JTextField();
        JTextField txtCorreo = new JTextField();
        JPasswordField txtContrasena = new JPasswordField();
        JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"ALUMNO", "PROFESOR", "ADMIN"});
        JTextField txtTelefono = new JTextField();
        JTextField txtDireccion = new JTextField();
        
        formPanel.add(new JLabel("Nombre Completo:"));
        formPanel.add(txtNombre);
        formPanel.add(new JLabel("Correo Electronico:"));
        formPanel.add(txtCorreo);
        formPanel.add(new JLabel("Contraseña:"));
        formPanel.add(txtContrasena);
        formPanel.add(new JLabel("Tipo de Usuario:"));
        formPanel.add(cmbTipo);
        formPanel.add(new JLabel("Telefono:"));
        formPanel.add(txtTelefono);
        formPanel.add(new JLabel("Direccion:"));
        formPanel.add(txtDireccion);
        
        JPanel buttonPanel = new JPanel();
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        
        buttonPanel.add(btnGuardar);
        buttonPanel.add(btnCancelar);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        btnGuardar.addActionListener(e -> {
            guardarNuevoUsuario(txtNombre.getText(), txtCorreo.getText(), 
                              new String(txtContrasena.getPassword()),
                              (String) cmbTipo.getSelectedItem(),
                              txtTelefono.getText(), txtDireccion.getText(), dialog);
        });
        
        btnCancelar.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }

    private void guardarNuevoUsuario(String nombre, String correo, String contrasena, 
                                   String tipo, String telefono, String direccion, JDialog dialog) {
        try {
            if (nombre.isEmpty() || correo.isEmpty() || contrasena.isEmpty()) {
                mostrarError("Nombre, correo y contraseña son obligatorios");
                return;
            }
            
            Usuario nuevoUsuario = usuarioService.registrarUsuario(nombre, correo, contrasena, tipo);
            
            // Actualizar información adicional si se proporcionó
            if (!telefono.isEmpty() || !direccion.isEmpty()) {
                usuarioService.actualizarUsuario(nuevoUsuario.getIdUsuario(), nombre, telefono, direccion);
            }
            
            JOptionPane.showMessageDialog(dialog, "Usuario agregado exitosamente", 
                                        "Exito", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            actualizarDatos();
            
        } catch (Exception ex) {
            mostrarError("Error al agregar usuario: " + ex.getMessage());
        }
    }

    private void editarUsuario() {
        int selectedRow = tablaUsuarios.getSelectedRow();
        if (selectedRow == -1) {
            mostrarAdvertencia("Por favor seleccione un usuario para editar");
            return;
        }
        
        int idUsuario = (Integer) modeloTabla.getValueAt(selectedRow, 0);
        Usuario usuario = usuarioService.buscarUsuarioPorId(idUsuario);
        
        if (usuario == null) {
            mostrarError("Usuario no encontrado");
            return;
        }
        
        JDialog dialog = new JDialog();
        dialog.setTitle("Editar Usuario");
        dialog.setModal(true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField txtNombre = new JTextField(usuario.getNombreCompleto());
        JTextField txtCorreo = new JTextField(usuario.getCorreo());
        txtCorreo.setEditable(false); // El correo no se puede cambiar
        
        JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"ALUMNO", "PROFESOR", "ADMIN"});
        cmbTipo.setSelectedItem(usuario.getTipoUsuario());
        
        JComboBox<String> cmbEstado = new JComboBox<>(new String[]{"ACTIVO", "BLOQUEADO", "INACTIVO"});
        cmbEstado.setSelectedItem(usuario.getEstadoCuenta());
        
        JTextField txtTelefono = new JTextField(usuario.getTelefono() != null ? usuario.getTelefono() : "");
        JTextField txtDireccion = new JTextField(usuario.getDireccion() != null ? usuario.getDireccion() : "");
        
        formPanel.add(new JLabel("Nombre Completo:"));
        formPanel.add(txtNombre);
        formPanel.add(new JLabel("Correo Electronico:"));
        formPanel.add(txtCorreo);
        formPanel.add(new JLabel("Tipo de Usuario:"));
        formPanel.add(cmbTipo);
        formPanel.add(new JLabel("Estado de Cuenta:"));
        formPanel.add(cmbEstado);
        formPanel.add(new JLabel("Telefono:"));
        formPanel.add(txtTelefono);
        formPanel.add(new JLabel("Direccion:"));
        formPanel.add(txtDireccion);
        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));
        
        JPanel buttonPanel = new JPanel();
        JButton btnGuardar = new JButton("Guardar Cambios");
        JButton btnCancelar = new JButton("Cancelar");
        
        buttonPanel.add(btnGuardar);
        buttonPanel.add(btnCancelar);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        btnGuardar.addActionListener(e -> {
            guardarCambiosUsuario(usuario, txtNombre.getText(), 
                                (String) cmbTipo.getSelectedItem(),
                                (String) cmbEstado.getSelectedItem(),
                                txtTelefono.getText(), txtDireccion.getText(), dialog);
        });
        
        btnCancelar.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }

    private void guardarCambiosUsuario(Usuario usuario, String nombre, String tipo, 
                                     String estado, String telefono, String direccion, JDialog dialog) {
        try {
            Usuario admin = usuarioService.getUsuarioAutenticado();
            
            if (admin != null && admin.esAdministrador()) {
                // Solo administradores pueden cambiar tipo y estado
                usuarioService.cambiarTipoUsuario(usuario.getIdUsuario(), tipo, admin);
                usuarioService.cambiarEstadoCuenta(usuario.getIdUsuario(), estado, admin);
            }
            
            // Actualizar información básica
            usuarioService.actualizarUsuario(usuario.getIdUsuario(), nombre, telefono, direccion);
            
            JOptionPane.showMessageDialog(dialog, "Usuario actualizado exitosamente", 
                                        "Exito", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            actualizarDatos();
            
        } catch (Exception ex) {
            mostrarError("Error al actualizar usuario: " + ex.getMessage());
        }
    }

    private void eliminarUsuario() {
        int selectedRow = tablaUsuarios.getSelectedRow();
        if (selectedRow == -1) {
            mostrarAdvertencia("Por favor seleccione un usuario para eliminar");
            return;
        }
        
        int idUsuario = (Integer) modeloTabla.getValueAt(selectedRow, 0);
        String nombreUsuario = (String) modeloTabla.getValueAt(selectedRow, 1);
        
        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Esta seguro de eliminar al usuario: " + nombreUsuario + "?\nEsta accion no se puede deshacer.",
            "Confirmar Eliminacion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                Usuario admin = usuarioService.getUsuarioAutenticado();
                if (admin == null || !admin.esAdministrador()) {
                    mostrarError("Solo los administradores pueden eliminar usuarios");
                    return;
                }
                
                boolean eliminado = usuarioService.eliminarUsuario(idUsuario, admin);
                if (eliminado) {
                    JOptionPane.showMessageDialog(this, "Usuario eliminado exitosamente", 
                                                "Exito", JOptionPane.INFORMATION_MESSAGE);
                    actualizarDatos();
                } else {
                    mostrarError("No se pudo eliminar el usuario");
                }
            } catch (Exception ex) {
                mostrarError("Error al eliminar usuario: " + ex.getMessage());
            }
        }
    }

    private void cambiarEstadoUsuario() {
        int selectedRow = tablaUsuarios.getSelectedRow();
        if (selectedRow == -1) {
            mostrarAdvertencia("Por favor seleccione un usuario");
            return;
        }
        
        int idUsuario = (Integer) modeloTabla.getValueAt(selectedRow, 0);
        String nombreUsuario = (String) modeloTabla.getValueAt(selectedRow, 1);
        String estadoActual = (String) modeloTabla.getValueAt(selectedRow, 4);
        
        String nuevoEstado = JOptionPane.showInputDialog(this,
            "Cambiar estado para: " + nombreUsuario + "\nEstado actual: " + estadoActual + 
            "\nNuevo estado (ACTIVO/BLOQUEADO/INACTIVO):",
            estadoActual);
        
        if (nuevoEstado != null && !nuevoEstado.trim().isEmpty()) {
            try {
                Usuario admin = usuarioService.getUsuarioAutenticado();
                if (admin != null && admin.esAdministrador()) {
                    usuarioService.cambiarEstadoCuenta(idUsuario, nuevoEstado.toUpperCase(), admin);
                    JOptionPane.showMessageDialog(this, "Estado actualizado exitosamente");
                    actualizarDatos();
                } else {
                    mostrarError("Solo los administradores pueden cambiar estados de cuenta");
                }
            } catch (Exception ex) {
                mostrarError("Error al cambiar estado: " + ex.getMessage());
            }
        }
    }

public void actualizarDatos() {
    try {
        System.out.println("🔄 Actualizando datos de usuarios...");
        List<Usuario> usuarios = usuarioService.obtenerTodosLosUsuarios();
        
        System.out.println("📊 Total de usuarios obtenidos: " + usuarios.size());
        
        // Depuración: verificar cada usuario
        for (int i = 0; i < usuarios.size(); i++) {
            Usuario u = usuarios.get(i);
            if (u == null) {
                System.err.println("❌ Usuario nulo en posición: " + i);
            } else {
                System.out.println("👤 Usuario " + i + ": " + u.getNombreCompleto() + 
                                 " - " + u.getCorreo() + " - " + u.getTipoUsuario());
            }
        }
        
        actualizarTabla(usuarios);
        
    } catch (Exception ex) {
        System.err.println("❌ Error al actualizar datos de usuarios: " + ex.getMessage());
        ex.printStackTrace();
        mostrarError("Error al cargar usuarios: " + ex.getMessage());
    }
}

private void actualizarTabla(List<Usuario> usuarios) {
    modeloTabla.setRowCount(0); // Limpiar tabla
    
    for (Usuario usuario : usuarios) {
        // Verificación de nulos para evitar el error "Cannot invoke "String.lastIndexOf(String)" because "usuario" is null"
        if (usuario == null) {
            System.err.println("⚠️ Usuario nulo encontrado, omitiendo...");
            continue;
        }
        
        Object[] fila = {
            usuario.getIdUsuario(),
            usuario.getNombreCompleto() != null ? usuario.getNombreCompleto() : "N/A",
            usuario.getCorreo() != null ? usuario.getCorreo() : "N/A",
            usuario.getTipoUsuario() != null ? usuario.getTipoUsuario() : "N/A",
            usuario.getEstadoCuenta() != null ? usuario.getEstadoCuenta() : "N/A",
            usuario.getTelefono() != null ? usuario.getTelefono() : "N/A",
            usuario.getFechaUltimoAcceso() != null ? usuario.getFechaUltimoAcceso().toString() : "Nunca",
            usuario.getFechaRegistro() != null ? usuario.getFechaRegistro().toString() : "N/A"
        };
        modeloTabla.addRow(fila);
    }
    
    System.out.println("✅ Tabla actualizada con " + modeloTabla.getRowCount() + " registros");
}

    // Métodos auxiliares para mostrar mensajes
    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    private void mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Advertencia", JOptionPane.WARNING_MESSAGE);
    }
    
    
 
}
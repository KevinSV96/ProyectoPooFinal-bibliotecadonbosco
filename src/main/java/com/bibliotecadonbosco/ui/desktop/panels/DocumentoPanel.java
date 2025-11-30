package com.bibliotecadonbosco.ui.desktop.panels;

import com.bibliotecadonbosco.entities.Documento;
import com.bibliotecadonbosco.entities.Ejemplar;
import com.bibliotecadonbosco.services.DocumentoService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class DocumentoPanel extends JPanel {
    private DocumentoService documentoService;
    
    private JTable tablaDocumentos;
    private DefaultTableModel modeloTablaDocumentos;
    private JTable tablaEjemplares;
    private DefaultTableModel modeloTablaEjemplares;
    
    private JTextField txtBusqueda;
    private JComboBox<String> cmbTipoBusqueda;
    private JButton btnBuscar;
    private JButton btnAgregarDocumento;
    private JButton btnEditarDocumento;
    private JButton btnEliminarDocumento;
    private JButton btnAgregarEjemplar;
    private JButton btnCambiarEstadoEjemplar;
    private JButton btnActualizar;
    
    private JComboBox<String> cmbFiltroTipo;
    private JButton btnMostrarEstadisticas;

    public DocumentoPanel(DocumentoService documentoService) {
        this.documentoService = documentoService;
        initializeUI();
        actualizarDatos();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        
        // Panel de título
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(240, 240, 240));
        JLabel lblTitle = new JLabel("Gestion de Documentos y Ejemplares");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        titlePanel.add(lblTitle);
        
        // Panel superior con controles
        JPanel topPanel = new JPanel(new BorderLayout());
        
        // Panel de búsqueda y filtros
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Busqueda de Documentos"));
        
        cmbTipoBusqueda = new JComboBox<>(new String[]{
            "Titulo", "Autor", "Tema", "ISBN", "Clasificacion"
        });
        txtBusqueda = new JTextField(20);
        btnBuscar = new JButton("Buscar");
        
        cmbFiltroTipo = new JComboBox<>(new String[]{
            "Todos los tipos", "LIBRO", "REVISTA", "TESIS", "CD", "OBRA", "PERIODICO"
        });
        
        searchPanel.add(new JLabel("Buscar por:"));
        searchPanel.add(cmbTipoBusqueda);
        searchPanel.add(txtBusqueda);
        searchPanel.add(btnBuscar);
        searchPanel.add(new JLabel("Filtrar por tipo:"));
        searchPanel.add(cmbFiltroTipo);
        
        // Panel de botones de acción para documentos
        JPanel docButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        docButtonPanel.setBorder(BorderFactory.createTitledBorder("Acciones Documentos"));
        
        btnAgregarDocumento = new JButton("Agregar Documento");
        btnEditarDocumento = new JButton("Editar Documento");
        btnEliminarDocumento = new JButton("Eliminar Documento");
        btnMostrarEstadisticas = new JButton("Estadisticas");
        btnActualizar = new JButton("Actualizar");
        
        // Colores para los botones
        btnAgregarDocumento.setBackground(new Color(46, 125, 50));
        btnAgregarDocumento.setForeground(Color.WHITE);
        btnEditarDocumento.setBackground(new Color(25, 118, 210));
        btnEditarDocumento.setForeground(Color.WHITE);
        btnEliminarDocumento.setBackground(new Color(198, 40, 40));
        btnEliminarDocumento.setForeground(Color.WHITE);
        btnMostrarEstadisticas.setBackground(new Color(101, 31, 255));
        btnMostrarEstadisticas.setForeground(Color.WHITE);
        
        docButtonPanel.add(btnAgregarDocumento);
        docButtonPanel.add(btnEditarDocumento);
        docButtonPanel.add(btnEliminarDocumento);
        docButtonPanel.add(btnMostrarEstadisticas);
        docButtonPanel.add(btnActualizar);
        
        // Panel de botones para ejemplares
        JPanel ejemplarButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ejemplarButtonPanel.setBorder(BorderFactory.createTitledBorder("Acciones Ejemplares"));
        
        btnAgregarEjemplar = new JButton("Agregar Ejemplar");
        btnCambiarEstadoEjemplar = new JButton("Cambiar Estado Ejemplar");
        
        btnAgregarEjemplar.setBackground(new Color(46, 125, 50));
        btnAgregarEjemplar.setForeground(Color.WHITE);
        btnCambiarEstadoEjemplar.setBackground(new Color(245, 124, 0));
        btnCambiarEstadoEjemplar.setForeground(Color.WHITE);
        
        ejemplarButtonPanel.add(btnAgregarEjemplar);
        ejemplarButtonPanel.add(btnCambiarEstadoEjemplar);
        
        // Combinar paneles de botones
        JPanel buttonPanel = new JPanel(new GridLayout(2, 1));
        buttonPanel.add(docButtonPanel);
        buttonPanel.add(ejemplarButtonPanel);
        
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        
        // Panel principal con pestañas para documentos y ejemplares
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Panel de documentos
        JPanel documentosPanel = crearPanelDocumentos();
        tabbedPane.addTab("Documentos", documentosPanel);
        
        // Panel de ejemplares
        JPanel ejemplaresPanel = crearPanelEjemplares();
        tabbedPane.addTab("Ejemplares", ejemplaresPanel);
        
        // Agregar componentes al panel principal
        add(titlePanel, BorderLayout.NORTH);
        add(topPanel, BorderLayout.CENTER);
        add(tabbedPane, BorderLayout.SOUTH);
        
        // Configurar eventos
        setupEventListeners();
    }

    private JPanel crearPanelDocumentos() {
        modeloTablaDocumentos = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        modeloTablaDocumentos.addColumn("ID");
        modeloTablaDocumentos.addColumn("Titulo");
        modeloTablaDocumentos.addColumn("Autor");
        modeloTablaDocumentos.addColumn("Tipo");
        modeloTablaDocumentos.addColumn("Año");
        modeloTablaDocumentos.addColumn("ISBN");
        modeloTablaDocumentos.addColumn("Ejemplares");
        modeloTablaDocumentos.addColumn("Disponibles");
        modeloTablaDocumentos.addColumn("Ubicacion");
        
        tablaDocumentos = new JTable(modeloTablaDocumentos);
        tablaDocumentos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaDocumentos.getTableHeader().setReorderingAllowed(false);
        
        // Mejorar la visualización de la tabla
        tablaDocumentos.setRowHeight(25);
        tablaDocumentos.getColumnModel().getColumn(0).setPreferredWidth(60);  // ID
        tablaDocumentos.getColumnModel().getColumn(1).setPreferredWidth(250); // Titulo
        tablaDocumentos.getColumnModel().getColumn(2).setPreferredWidth(150); // Autor
        tablaDocumentos.getColumnModel().getColumn(3).setPreferredWidth(80);  // Tipo
        tablaDocumentos.getColumnModel().getColumn(4).setPreferredWidth(50);  // Año
        tablaDocumentos.getColumnModel().getColumn(5).setPreferredWidth(120); // ISBN
        tablaDocumentos.getColumnModel().getColumn(6).setPreferredWidth(70);  // Ejemplares
        tablaDocumentos.getColumnModel().getColumn(7).setPreferredWidth(80);  // Disponibles
        
        JScrollPane scrollPane = new JScrollPane(tablaDocumentos);
        scrollPane.setPreferredSize(new Dimension(800, 300));
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }

    private JPanel crearPanelEjemplares() {
        modeloTablaEjemplares = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        modeloTablaEjemplares.addColumn("ID Ejemplar");
        modeloTablaEjemplares.addColumn("Codigo");
        modeloTablaEjemplares.addColumn("Documento");
        modeloTablaEjemplares.addColumn("Estado");
        modeloTablaEjemplares.addColumn("Ubicacion");
        modeloTablaEjemplares.addColumn("Fecha Adquisicion");
        modeloTablaEjemplares.addColumn("Notas");
        
        tablaEjemplares = new JTable(modeloTablaEjemplares);
        tablaEjemplares.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaEjemplares.getTableHeader().setReorderingAllowed(false);
        
        tablaEjemplares.setRowHeight(25);
        tablaEjemplares.getColumnModel().getColumn(0).setPreferredWidth(80);  // ID Ejemplar
        tablaEjemplares.getColumnModel().getColumn(1).setPreferredWidth(100); // Codigo
        tablaEjemplares.getColumnModel().getColumn(2).setPreferredWidth(200); // Documento
        tablaEjemplares.getColumnModel().getColumn(3).setPreferredWidth(80);  // Estado
        tablaEjemplares.getColumnModel().getColumn(4).setPreferredWidth(150); // Ubicacion
        
        JScrollPane scrollPane = new JScrollPane(tablaEjemplares);
        scrollPane.setPreferredSize(new Dimension(800, 300));
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }

    private void setupEventListeners() {
        btnBuscar.addActionListener(e -> buscarDocumentos());
        btnAgregarDocumento.addActionListener(e -> agregarDocumento());
        btnEditarDocumento.addActionListener(e -> editarDocumento());
        btnEliminarDocumento.addActionListener(e -> eliminarDocumento());
        btnAgregarEjemplar.addActionListener(e -> agregarEjemplar());
        btnCambiarEstadoEjemplar.addActionListener(e -> cambiarEstadoEjemplar());
        btnMostrarEstadisticas.addActionListener(e -> mostrarEstadisticas());
        btnActualizar.addActionListener(e -> actualizarDatos());
        
        // Filtro automático por tipo
        cmbFiltroTipo.addActionListener(e -> aplicarFiltroTipo());
        
        // Cuando se selecciona un documento, mostrar sus ejemplares
        tablaDocumentos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarEjemplaresDelDocumentoSeleccionado();
            }
        });
        
        // Doble click en documentos para editar
        tablaDocumentos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    editarDocumento();
                }
            }
        });
    }

    private void buscarDocumentos() {
        String criterio = (String) cmbTipoBusqueda.getSelectedItem();
        String valor = txtBusqueda.getText().trim();
        
        if (valor.isEmpty()) {
            actualizarDatos();
        } else {
            try {
                List<Documento> documentos = documentoService.busquedaAvanzada(criterio, valor);
                actualizarTablaDocumentos(documentos);
                // Limpiar tabla de ejemplares
                modeloTablaEjemplares.setRowCount(0);
            } catch (Exception ex) {
                mostrarError("Error al buscar documentos: " + ex.getMessage());
            }
        }
    }

    private void aplicarFiltroTipo() {
        String tipoSeleccionado = (String) cmbFiltroTipo.getSelectedItem();
        
        if ("Todos los tipos".equals(tipoSeleccionado)) {
            actualizarDatos();
        } else {
            try {
                List<Documento> documentos = documentoService.buscarDocumentosPorTipo(tipoSeleccionado);
                actualizarTablaDocumentos(documentos);
            } catch (Exception ex) {
                mostrarError("Error al filtrar documentos: " + ex.getMessage());
            }
        }
    }

    private void agregarDocumento() {
        JDialog dialog = new JDialog();
        dialog.setTitle("Agregar Nuevo Documento");
        dialog.setModal(true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        
        JPanel formPanel = new JPanel(new GridLayout(10, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField txtTitulo = new JTextField();
        JTextField txtAutor = new JTextField();
        JTextField txtAutoresSecundarios = new JTextField();
        JTextField txtAnio = new JTextField();
        JTextField txtEditorial = new JTextField();
        JTextField txtIsbn = new JTextField();
        JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"LIBRO", "REVISTA", "TESIS", "CD", "OBRA", "PERIODICO"});
        JTextField txtClasificacion = new JTextField();
        JTextField txtTemas = new JTextField();
        JTextField txtUbicacion = new JTextField();
        
        formPanel.add(new JLabel("Titulo*:"));
        formPanel.add(txtTitulo);
        formPanel.add(new JLabel("Autor Principal*:"));
        formPanel.add(txtAutor);
        formPanel.add(new JLabel("Autores Secundarios:"));
        formPanel.add(txtAutoresSecundarios);
        formPanel.add(new JLabel("Año Publicacion:"));
        formPanel.add(txtAnio);
        formPanel.add(new JLabel("Editorial:"));
        formPanel.add(txtEditorial);
        formPanel.add(new JLabel("ISBN:"));
        formPanel.add(txtIsbn);
        formPanel.add(new JLabel("Tipo Documento*:"));
        formPanel.add(cmbTipo);
        formPanel.add(new JLabel("Clasificacion:"));
        formPanel.add(txtClasificacion);
        formPanel.add(new JLabel("Temas (separados por coma):"));
        formPanel.add(txtTemas);
        formPanel.add(new JLabel("Ubicacion Fisica:"));
        formPanel.add(txtUbicacion);
        
        JPanel buttonPanel = new JPanel();
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        
        buttonPanel.add(btnGuardar);
        buttonPanel.add(btnCancelar);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        btnGuardar.addActionListener(e -> {
            guardarNuevoDocumento(txtTitulo.getText(), txtAutor.getText(),
                                txtAutoresSecundarios.getText(), txtAnio.getText(),
                                txtEditorial.getText(), txtIsbn.getText(),
                                (String) cmbTipo.getSelectedItem(),
                                txtClasificacion.getText(), txtTemas.getText(),
                                txtUbicacion.getText(), dialog);
        });
        
        btnCancelar.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }

    private void guardarNuevoDocumento(String titulo, String autor, String autoresSecundarios,
                                     String anioStr, String editorial, String isbn,
                                     String tipo, String clasificacion, String temas,
                                     String ubicacion, JDialog dialog) {
        try {
            // Validaciones
            if (titulo.isEmpty() || autor.isEmpty() || tipo.isEmpty()) {
                mostrarError("Titulo, autor y tipo son campos obligatorios");
                return;
            }
            
            int anio = 0;
            if (!anioStr.isEmpty()) {
                try {
                    anio = Integer.parseInt(anioStr);
                } catch (NumberFormatException ex) {
                    mostrarError("El año debe ser un numero valido");
                    return;
                }
            }
            
            // Registrar el documento
            Documento nuevoDocumento = documentoService.registrarDocumento(
                titulo, autor, tipo, isbn, anio
            );
            
            // Actualizar información adicional
            documentoService.actualizarDocumento(
                nuevoDocumento.getIdDocumento(),
                null, // descripción por ahora null
                temas,
                ubicacion
            );
            
            JOptionPane.showMessageDialog(dialog, "Documento agregado exitosamente", 
                                        "Exito", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            actualizarDatos();
            
        } catch (Exception ex) {
            mostrarError("Error al agregar documento: " + ex.getMessage());
        }
    }

    private void editarDocumento() {
        int selectedRow = tablaDocumentos.getSelectedRow();
        if (selectedRow == -1) {
            mostrarAdvertencia("Por favor seleccione un documento para editar");
            return;
        }
        
        String idDocumento = (String) modeloTablaDocumentos.getValueAt(selectedRow, 0);
        Documento documento = documentoService.buscarDocumentoPorId(idDocumento);
        
        if (documento == null) {
            mostrarError("Documento no encontrado");
            return;
        }
        
        JDialog dialog = new JDialog();
        dialog.setTitle("Editar Documento: " + documento.getTitulo());
        dialog.setModal(true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField txtDescripcion = new JTextField(documento.getDescripcion() != null ? documento.getDescripcion() : "");
        JTextField txtTemas = new JTextField(documento.getTemas() != null ? documento.getTemas() : "");
        JTextField txtUbicacion = new JTextField(documento.getUbicacionFisica() != null ? documento.getUbicacionFisica() : "");
        JTextField txtClasificacion = new JTextField(documento.getClasificacion() != null ? documento.getClasificacion() : "");
        JTextField txtEditorial = new JTextField(documento.getEditorial() != null ? documento.getEditorial() : "");
        JTextField txtIsbn = new JTextField(documento.getIsbn() != null ? documento.getIsbn() : "");
        
        formPanel.add(new JLabel("Descripcion:"));
        formPanel.add(txtDescripcion);
        formPanel.add(new JLabel("Temas:"));
        formPanel.add(txtTemas);
        formPanel.add(new JLabel("Ubicacion Fisica:"));
        formPanel.add(txtUbicacion);
        formPanel.add(new JLabel("Clasificacion:"));
        formPanel.add(txtClasificacion);
        formPanel.add(new JLabel("Editorial:"));
        formPanel.add(txtEditorial);
        formPanel.add(new JLabel("ISBN:"));
        formPanel.add(txtIsbn);
        
        JPanel buttonPanel = new JPanel();
        JButton btnGuardar = new JButton("Guardar Cambios");
        JButton btnCancelar = new JButton("Cancelar");
        
        buttonPanel.add(btnGuardar);
        buttonPanel.add(btnCancelar);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        btnGuardar.addActionListener(e -> {
            guardarCambiosDocumento(documento, txtDescripcion.getText(),
                                  txtTemas.getText(), txtUbicacion.getText(),
                                  txtClasificacion.getText(), txtEditorial.getText(),
                                  txtIsbn.getText(), dialog);
        });
        
        btnCancelar.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }

    private void guardarCambiosDocumento(Documento documento, String descripcion,
                                       String temas, String ubicacion, String clasificacion,
                                       String editorial, String isbn, JDialog dialog) {
        try {
            // Actualizar información básica
            documentoService.actualizarDocumento(
                documento.getIdDocumento(),
                descripcion,
                temas,
                ubicacion
            );
            
            JOptionPane.showMessageDialog(dialog, "Documento actualizado exitosamente", 
                                        "Exito", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            actualizarDatos();
            
        } catch (Exception ex) {
            mostrarError("Error al actualizar documento: " + ex.getMessage());
        }
    }

    private void eliminarDocumento() {
        int selectedRow = tablaDocumentos.getSelectedRow();
        if (selectedRow == -1) {
            mostrarAdvertencia("Por favor seleccione un documento para eliminar");
            return;
        }
        
        String idDocumento = (String) modeloTablaDocumentos.getValueAt(selectedRow, 0);
        String tituloDocumento = (String) modeloTablaDocumentos.getValueAt(selectedRow, 1);
        int cantidadEjemplares = (Integer) modeloTablaDocumentos.getValueAt(selectedRow, 6);
        
        if (cantidadEjemplares > 0) {
            mostrarError("No se puede eliminar un documento que tiene ejemplares registrados");
            return;
        }
        
        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Esta seguro de eliminar el documento: " + tituloDocumento + "?",
            "Confirmar Eliminacion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                boolean eliminado = documentoService.eliminarDocumento(idDocumento);
                if (eliminado) {
                    JOptionPane.showMessageDialog(this, "Documento eliminado exitosamente", 
                                                "Exito", JOptionPane.INFORMATION_MESSAGE);
                    actualizarDatos();
                } else {
                    mostrarError("No se pudo eliminar el documento");
                }
            } catch (Exception ex) {
                mostrarError("Error al eliminar documento: " + ex.getMessage());
            }
        }
    }

    private void agregarEjemplar() {
        int selectedRow = tablaDocumentos.getSelectedRow();
        if (selectedRow == -1) {
            mostrarAdvertencia("Por favor seleccione un documento para agregar un ejemplar");
            return;
        }
        
        String idDocumento = (String) modeloTablaDocumentos.getValueAt(selectedRow, 0);
        Documento documento = documentoService.buscarDocumentoPorId(idDocumento);
        
        JDialog dialog = new JDialog();
        dialog.setTitle("Agregar Ejemplar a: " + documento.getTitulo());
        dialog.setModal(true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JTextField txtCodigo = new JTextField();
        JTextField txtUbicacion = new JTextField();
        JTextField txtNotas = new JTextField();
        
        formPanel.add(new JLabel("Codigo Ejemplar*:"));
        formPanel.add(txtCodigo);
        formPanel.add(new JLabel("Ubicacion Especifica:"));
        formPanel.add(txtUbicacion);
        formPanel.add(new JLabel("Notas:"));
        formPanel.add(txtNotas);
        
        JPanel buttonPanel = new JPanel();
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        
        buttonPanel.add(btnGuardar);
        buttonPanel.add(btnCancelar);
        
        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        btnGuardar.addActionListener(e -> {
            guardarNuevoEjemplar(documento, txtCodigo.getText(),
                               txtUbicacion.getText(), txtNotas.getText(), dialog);
        });
        
        btnCancelar.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }

    private void guardarNuevoEjemplar(Documento documento, String codigo,
                                    String ubicacion, String notas, JDialog dialog) {
        try {
            if (codigo.isEmpty()) {
                mostrarError("El codigo del ejemplar es obligatorio");
                return;
            }
            
            Ejemplar nuevoEjemplar = documentoService.agregarEjemplar(documento, codigo, ubicacion);
            
            if (!notas.isEmpty()) {
                nuevoEjemplar.setNotas(notas);
                // Aquí necesitaríamos actualizar el ejemplar en la base de datos
            }
            
            JOptionPane.showMessageDialog(dialog, "Ejemplar agregado exitosamente", 
                                        "Exito", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            cargarEjemplaresDelDocumentoSeleccionado(); // Actualizar lista de ejemplares
            
        } catch (Exception ex) {
            mostrarError("Error al agregar ejemplar: " + ex.getMessage());
        }
    }

    private void cambiarEstadoEjemplar() {
        int selectedRow = tablaEjemplares.getSelectedRow();
        if (selectedRow == -1) {
            mostrarAdvertencia("Por favor seleccione un ejemplar");
            return;
        }
        
        String codigoEjemplar = (String) modeloTablaEjemplares.getValueAt(selectedRow, 1);
        String estadoActual = (String) modeloTablaEjemplares.getValueAt(selectedRow, 3);
        
        String[] estados = {"DISPONIBLE", "PRESTADO", "DANADO", "PERDIDO", "EN_REPARACION"};
        String nuevoEstado = (String) JOptionPane.showInputDialog(this,
            "Cambiar estado para ejemplar: " + codigoEjemplar +
            "\nEstado actual: " + estadoActual,
            "Cambiar Estado Ejemplar",
            JOptionPane.QUESTION_MESSAGE,
            null,
            estados,
            estadoActual);
        
        if (nuevoEstado != null && !nuevoEstado.equals(estadoActual)) {
            try {
                documentoService.cambiarEstadoEjemplar(codigoEjemplar, nuevoEstado);
                JOptionPane.showMessageDialog(this, "Estado del ejemplar actualizado");
                cargarEjemplaresDelDocumentoSeleccionado();
            } catch (Exception ex) {
                mostrarError("Error al cambiar estado: " + ex.getMessage());
            }
        }
    }

    private void mostrarEstadisticas() {
        documentoService.mostrarEstadisticas();
        documentoService.reporteDocumentosPopulares();
    }

    private void cargarEjemplaresDelDocumentoSeleccionado() {
        int selectedRow = tablaDocumentos.getSelectedRow();
        if (selectedRow == -1) {
            modeloTablaEjemplares.setRowCount(0);
            return;
        }
        
        String idDocumento = (String) modeloTablaDocumentos.getValueAt(selectedRow, 0);
        Documento documento = documentoService.buscarDocumentoPorId(idDocumento);
        
        if (documento != null) {
            try {
                List<Ejemplar> ejemplares = documentoService.obtenerEjemplaresDeDocumento(documento);
                actualizarTablaEjemplares(ejemplares);
            } catch (Exception ex) {
                mostrarError("Error al cargar ejemplares: " + ex.getMessage());
            }
        }
    }

    public void actualizarDatos() {
        try {
            List<Documento> documentos = documentoService.obtenerTodosLosDocumentos();
            actualizarTablaDocumentos(documentos);
            // Limpiar tabla de ejemplares
            modeloTablaEjemplares.setRowCount(0);
        } catch (Exception ex) {
            mostrarError("Error al cargar documentos: " + ex.getMessage());
        }
    }

    private void actualizarTablaDocumentos(List<Documento> documentos) {
        modeloTablaDocumentos.setRowCount(0);
        
        for (Documento doc : documentos) {
            Object[] fila = {
                doc.getIdDocumento(),
                doc.getTitulo(),
                doc.getAutor(),
                doc.getTipoDocumento(),
                doc.getAñoPublicacion(),
                doc.getIsbn() != null ? doc.getIsbn() : "N/A",
                doc.getCantidadEjemplares(),
                doc.getEjemplaresDisponibles(),
                doc.getUbicacionFisica() != null ? doc.getUbicacionFisica() : "N/A"
            };
            modeloTablaDocumentos.addRow(fila);
        }
    }

    private void actualizarTablaEjemplares(List<Ejemplar> ejemplares) {
        modeloTablaEjemplares.setRowCount(0);
        
        for (Ejemplar ej : ejemplares) {
            Object[] fila = {
                ej.getIdEjemplar(),
                ej.getCodigoEjemplar(),
                ej.getDocumento().getTitulo(),
                ej.getEstado(),
                ej.getUbicacionEspecifica() != null ? ej.getUbicacionEspecifica() : "N/A",
                ej.getFechaAdquisicion(),
                ej.getNotas() != null ? ej.getNotas() : "N/A"
            };
            modeloTablaEjemplares.addRow(fila);
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    private void mostrarAdvertencia(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Advertencia", JOptionPane.WARNING_MESSAGE);
    }
}
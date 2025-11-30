package com.bibliotecadonbosco.services;

import com.bibliotecadonbosco.entities.Documento;
import com.bibliotecadonbosco.entities.Ejemplar;
import com.bibliotecadonbosco.repository.DocumentoRepository;
import com.bibliotecadonbosco.repository.EjemplarRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar toda la lógica de negocio relacionada con documentos y ejemplares - Integrado con BD
 */
public class DocumentoService {
    private DocumentoRepository documentoRepository;
    private EjemplarRepository ejemplarRepository;
    
    // Tipos de documento permitidos
    public static final String LIBRO = "LIBRO";
    public static final String REVISTA = "REVISTA";
    public static final String TESIS = "TESIS";
    public static final String CD = "CD";
    public static final String OBRA = "OBRA";
    public static final String PERIODICO = "PERIODICO";
    
    // Estados de ejemplar
    public static final String DISPONIBLE = "DISPONIBLE";
    public static final String PRESTADO = "PRESTADO";
    public static final String DANADO = "DANADO";
    public static final String PERDIDO = "PERDIDO";
    public static final String EN_REPARACION = "EN_REPARACION";
    
    public DocumentoService() {
        this.documentoRepository = new DocumentoRepository();
        this.ejemplarRepository = new EjemplarRepository();
        
        // Verificar si hay documentos, si no, crear algunos de ejemplo
        if (documentoRepository.findAll().isEmpty()) {
            crearDocumentosEjemplo();
        }
    }
    
    /**
     * Crea algunos documentos de ejemplo para pruebas
     */
    private void crearDocumentosEjemplo() {
        try {
            // Libro 1
            Documento libro1 = new Documento();
            libro1.setIdDocumento("DOC001");
            libro1.setTitulo("Cien años de soledad");
            libro1.setAutor("Gabriel García Márquez");
            libro1.setTipoDocumento(LIBRO);
            libro1.setIsbn("978-8439728362");
            libro1.setAñoPublicacion(1967);
            libro1.setEditorial("Editorial Sudamericana");
            libro1.setClasificacion("863.64 G216c");
            libro1.setDescripcion("Novela del realismo mágico que narra la historia de la familia Buendía en Macondo");
            libro1.setTemas("Realismo mágico, Literatura latinoamericana, Familia");
            libro1.setIdioma("Español");
            libro1.setNumeroPaginas(471);
            libro1.setEdicion("1a edición");
            libro1.setUbicacionFisica("Estante A-1");
            libro1.setCantidadEjemplares(2);
            libro1.setEjemplaresDisponibles(2);
            documentoRepository.save(libro1);
            
            // Agregar ejemplares al libro 1
            agregarEjemplar(libro1, "LIB-001", "Estante A-1, Sección Literatura");
            agregarEjemplar(libro1, "LIB-002", "Estante A-1, Sección Literatura");
            
            // Libro 2
            Documento libro2 = new Documento();
            libro2.setIdDocumento("DOC002");
            libro2.setTitulo("El principito");
            libro2.setAutor("Antoine de Saint-Exupéry");
            libro2.setTipoDocumento(LIBRO);
            libro2.setIsbn("978-0156013987");
            libro2.setAñoPublicacion(1943);
            libro2.setEditorial("Reynal & Hitchcock");
            libro2.setClasificacion("843.912 S145p");
            libro2.setDescripcion("Fábula poética sobre un pequeño príncipe que viaja por el universo");
            libro2.setTemas("Fábula, Filosofía, Aventura");
            libro2.setIdioma("Español");
            libro2.setNumeroPaginas(96);
            libro2.setEdicion("Edición ilustrada");
            libro2.setUbicacionFisica("Estante A-2");
            libro2.setCantidadEjemplares(1);
            libro2.setEjemplaresDisponibles(1);
            documentoRepository.save(libro2);
            
            agregarEjemplar(libro2, "LIB-003", "Estante A-2, Sección Infantil");
            
            // Revista
            Documento revista = new Documento();
            revista.setIdDocumento("DOC003");
            revista.setTitulo("National Geographic");
            revista.setAutor("Varios Autores");
            revista.setTipoDocumento(REVISTA);
            revista.setAñoPublicacion(2024);
            revista.setClasificacion("050 N277");
            revista.setDescripcion("Revista mensual de geografía, ciencia, historia y cultura");
            revista.setTemas("Ciencia, Naturaleza, Cultura, Fotografía");
            revista.setIdioma("Español");
            revista.setUbicacionFisica("Hemeroteca, Sección Revistas");
            revista.setCantidadEjemplares(1);
            revista.setEjemplaresDisponibles(1);
            documentoRepository.save(revista);
            
            agregarEjemplar(revista, "REV-001", "Hemeroteca, Sección Revistas 2024");
            
            System.out.println("✅ Documentos de ejemplo creados en BD");
            
        } catch (Exception e) {
            System.err.println("❌ Error al crear documentos de ejemplo: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Registra un nuevo documento en el catálogo
     */
    public Documento registrarDocumento(String titulo, String autor, String tipoDocumento, String isbn, int añoPublicacion) {
        // Validaciones previas
        validarNuevoDocumento(titulo, autor, tipoDocumento);
        
        // Generar ID único para el documento
        String idDocumento = generarIdDocumento();
        
        // Crear el documento
        Documento nuevoDocumento = new Documento();
        nuevoDocumento.setIdDocumento(idDocumento);
        nuevoDocumento.setTitulo(titulo);
        nuevoDocumento.setAutor(autor);
        nuevoDocumento.setTipoDocumento(tipoDocumento);
        nuevoDocumento.setIsbn(isbn);
        nuevoDocumento.setAñoPublicacion(añoPublicacion);
        nuevoDocumento.setCantidadEjemplares(0);
        nuevoDocumento.setEjemplaresDisponibles(0);
        
        // Guardar en la base de datos
        return documentoRepository.save(nuevoDocumento);
    }
    
    /**
     * Genera un ID único para un nuevo documento
     */
    private String generarIdDocumento() {
        // Obtener el último ID y generar el siguiente
        List<Documento> documentos = documentoRepository.findAll();
        if (documentos.isEmpty()) {
            return "DOC001";
        }
        
        // Encontrar el máximo ID numérico
        int maxId = 0;
        for (Documento doc : documentos) {
            try {
                String idStr = doc.getIdDocumento().replace("DOC", "");
                if (idStr.matches("\\d+")) {
                    int idNum = Integer.parseInt(idStr);
                    if (idNum > maxId) {
                        maxId = idNum;
                    }
                }
            } catch (NumberFormatException e) {
                // Ignorar IDs que no siguen el formato esperado
                continue;
            }
        }
        
        return String.format("DOC%03d", maxId + 1);
    }
    
    /**
     * Valida los datos para un nuevo documento
     */
    private void validarNuevoDocumento(String titulo, String autor, String tipoDocumento) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título es requerido");
        }
        
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("El autor es requerido");
        }
        
        if (tipoDocumento == null || !esTipoDocumentoValido(tipoDocumento)) {
            throw new IllegalArgumentException("Tipo de documento inválido. Debe ser: LIBRO, REVISTA, TESIS, CD, OBRA, PERIODICO");
        }
        
        // Validar que no exista un documento con el mismo título y autor
        if (documentoRepository.existsByTitleAndAuthor(titulo, autor)) {
            throw new IllegalStateException("Ya existe un documento con el mismo título y autor: " + titulo + " - " + autor);
        }
    }
    
    /**
     * Verifica si un tipo de documento es válido
     */
    private boolean esTipoDocumentoValido(String tipoDocumento) {
        return LIBRO.equals(tipoDocumento) || REVISTA.equals(tipoDocumento) || 
               TESIS.equals(tipoDocumento) || CD.equals(tipoDocumento) || 
               OBRA.equals(tipoDocumento) || PERIODICO.equals(tipoDocumento);
    }
    
    /**
     * Agrega un nuevo ejemplar a un documento
     */
    public Ejemplar agregarEjemplar(Documento documento, String codigoEjemplar, String ubicacionEspecifica) {
        if (documento == null) {
            throw new IllegalArgumentException("El documento no puede ser nulo");
        }
        
        if (codigoEjemplar == null || codigoEjemplar.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del ejemplar es requerido");
        }
        
        // Verificar que el documento exista en la BD
        Documento documentoBD = documentoRepository.findById(documento.getIdDocumento());
        if (documentoBD == null) {
            throw new IllegalArgumentException("El documento no existe en el sistema");
        }
        
        // Verificar que el código no esté en uso
        if (ejemplarRepository.existsByCode(codigoEjemplar)) {
            throw new IllegalStateException("Ya existe un ejemplar con el código: " + codigoEjemplar);
        }
        
        // Crear el ejemplar
        Ejemplar nuevoEjemplar = new Ejemplar();
        nuevoEjemplar.setDocumento(documentoBD);
        nuevoEjemplar.setCodigoEjemplar(codigoEjemplar);
        nuevoEjemplar.setEstado(DISPONIBLE);
        nuevoEjemplar.setUbicacionEspecifica(ubicacionEspecifica);
        nuevoEjemplar.setFechaAdquisicion(LocalDate.now());
        
        // Guardar en la base de datos (el trigger se encargará de actualizar los contadores)
        return ejemplarRepository.save(nuevoEjemplar);
    }
    
    /**
     * Busca documentos por título (búsqueda parcial)
     */
    public List<Documento> buscarDocumentosPorTitulo(String titulo) {
        return documentoRepository.findByTitle(titulo);
    }
    
    /**
     * Busca documentos por autor (búsqueda parcial)
     */
    public List<Documento> buscarDocumentosPorAutor(String autor) {
        return documentoRepository.findByAuthor(autor);
    }
    
    /**
     * Busca documentos por tema/palabra clave
     */
    public List<Documento> buscarDocumentosPorTema(String tema) {
        return documentoRepository.findByTopic(tema);
    }
    
    /**
     * Busca documentos por tipo
     */
    public List<Documento> buscarDocumentosPorTipo(String tipoDocumento) {
        return documentoRepository.findByType(tipoDocumento);
    }
    
    /**
     * Busca documentos por año de publicación
     */
    public List<Documento> buscarDocumentosPorAño(int año) {
        // Como no tenemos un método específico en el repository, lo filtramos manualmente
        return documentoRepository.findAll().stream()
            .filter(d -> d.getAñoPublicacion() == año)
            .collect(Collectors.toList());
    }
    
    /**
     * Búsqueda avanzada con múltiples criterios
     */
    public List<Documento> busquedaAvanzada(String criterio, String valor) {
        if (criterio == null || valor == null) {
            return new ArrayList<>();
        }
        
        switch (criterio.toUpperCase()) {
            case "TITULO":
                return buscarDocumentosPorTitulo(valor);
            case "AUTOR":
                return buscarDocumentosPorAutor(valor);
            case "TEMA":
                return buscarDocumentosPorTema(valor);
            case "TIPO":
                return buscarDocumentosPorTipo(valor);
            case "ISBN":
                Documento doc = documentoRepository.findByIsbn(valor);
                List<Documento> resultado = new ArrayList<>();
                if (doc != null) {
                    resultado.add(doc);
                }
                return resultado;
            case "CLASIFICACION":
                return documentoRepository.findAll().stream()
                    .filter(d -> d.getClasificacion() != null && d.getClasificacion().contains(valor))
                    .collect(Collectors.toList());
            default:
                return new ArrayList<>();
        }
    }
    
    /**
     * Busca ejemplares por código
     */
    public Ejemplar buscarEjemplarPorCodigo(String codigoEjemplar) {
        return ejemplarRepository.findByCode(codigoEjemplar);
    }
    
    /**
     * Busca ejemplares disponibles de un documento
     */
    public List<Ejemplar> buscarEjemplaresDisponibles(Documento documento) {
        // Usar el método existente y filtrar por estado disponible
        return ejemplarRepository.findByDocument(documento.getIdDocumento()).stream()
            .filter(e -> DISPONIBLE.equals(e.getEstado()))
            .collect(Collectors.toList());
    }
    
    /**
     * Obtiene todos los ejemplares de un documento
     */
    public List<Ejemplar> obtenerEjemplaresDeDocumento(Documento documento) {
        return ejemplarRepository.findByDocument(documento.getIdDocumento());
    }
    
    /**
     * Obtiene todos los documentos del catálogo
     */
    public List<Documento> obtenerTodosLosDocumentos() {
        return documentoRepository.findAll();
    }
    
    /**
     * Obtiene todos los ejemplares
     */
    public List<Ejemplar> obtenerTodosLosEjemplares() {
        return ejemplarRepository.findAll();
    }
    
    /**
     * Actualiza la información de un documento
     */
    public Documento actualizarDocumento(String idDocumento, String descripcion, String temas, String ubicacionFisica) {
        Documento documento = documentoRepository.findById(idDocumento);
        
        if (documento == null) {
            throw new IllegalArgumentException("Documento no encontrado: " + idDocumento);
        }
        
        if (descripcion != null) {
            documento.setDescripcion(descripcion);
        }
        
        if (temas != null) {
            documento.setTemas(temas);
        }
        
        if (ubicacionFisica != null) {
            documento.setUbicacionFisica(ubicacionFisica);
        }
        
        return documentoRepository.update(documento);
    }
    
    /**
     * Cambia el estado de un ejemplar
     */
    public Ejemplar cambiarEstadoEjemplar(String codigoEjemplar, String nuevoEstado) {
        Ejemplar ejemplar = ejemplarRepository.findByCode(codigoEjemplar);
        
        if (ejemplar == null) {
            throw new IllegalArgumentException("Ejemplar no encontrado: " + codigoEjemplar);
        }
        
        if (!esEstadoEjemplarValido(nuevoEstado)) {
            throw new IllegalArgumentException("Estado de ejemplar inválido: " + nuevoEstado);
        }
        
        // Cambiar estado usando el repository
        ejemplarRepository.updateStatus(ejemplar.getIdEjemplar(), nuevoEstado);
        
        // Recargar el ejemplar actualizado
        return ejemplarRepository.findByCode(codigoEjemplar);
    }
    
    /**
     * Verifica si un estado de ejemplar es válido
     */
    private boolean esEstadoEjemplarValido(String estado) {
        return DISPONIBLE.equals(estado) || PRESTADO.equals(estado) || 
               DANADO.equals(estado) || PERDIDO.equals(estado) || 
               EN_REPARACION.equals(estado);
    }
    
    /**
     * Marca un ejemplar como dañado
     */
    public Ejemplar marcarEjemplarComoDanado(String codigoEjemplar, String notas) {
        Ejemplar ejemplar = ejemplarRepository.findByCode(codigoEjemplar);
        
        if (ejemplar == null) {
            throw new IllegalArgumentException("Ejemplar no encontrado: " + codigoEjemplar);
        }
        
        // Cambiar estado a dañado
        ejemplarRepository.updateStatus(ejemplar.getIdEjemplar(), DANADO);
        
        // Actualizar notas si se proporcionan
        if (notas != null) {
            ejemplar.setNotas(notas);
            ejemplarRepository.update(ejemplar);
        }
        
        System.out.println("✅ Ejemplar marcado como dañado: " + codigoEjemplar);
        return ejemplarRepository.findByCode(codigoEjemplar);
    }
    
    /**
     * Repara un ejemplar dañado
     */
    public Ejemplar repararEjemplar(String codigoEjemplar) {
        Ejemplar ejemplar = ejemplarRepository.findByCode(codigoEjemplar);
        
        if (ejemplar == null) {
            throw new IllegalArgumentException("Ejemplar no encontrado: " + codigoEjemplar);
        }
        
        // Solo reparar si está dañado o en reparación
        if (DANADO.equals(ejemplar.getEstado()) || EN_REPARACION.equals(ejemplar.getEstado())) {
            ejemplarRepository.updateStatus(ejemplar.getIdEjemplar(), DISPONIBLE);
            System.out.println("✅ Ejemplar reparado: " + codigoEjemplar);
        } else {
            System.out.println("ℹ️ El ejemplar no necesita reparación. Estado actual: " + ejemplar.getEstado());
        }
        
        return ejemplarRepository.findByCode(codigoEjemplar);
    }
    
    /**
     * Busca un documento por su ID
     */
    public Documento buscarDocumentoPorId(String idDocumento) {
        return documentoRepository.findById(idDocumento);
    }
    
    /**
     * Elimina un documento (solo si no tiene ejemplares)
     */
    public boolean eliminarDocumento(String idDocumento) {
        Documento documento = documentoRepository.findById(idDocumento);
        
        if (documento == null) {
            throw new IllegalArgumentException("Documento no encontrado: " + idDocumento);
        }
        
        // Verificar que no tenga ejemplares
        if (documento.getCantidadEjemplares() > 0) {
            throw new IllegalStateException("No se puede eliminar un documento que tiene ejemplares registrados");
        }
        
        return documentoRepository.delete(idDocumento);
    }
    
    /**
     * Elimina un ejemplar (solo si no está prestado)
     */
    public boolean eliminarEjemplar(String codigoEjemplar) {
        Ejemplar ejemplar = ejemplarRepository.findByCode(codigoEjemplar);
        
        if (ejemplar == null) {
            throw new IllegalArgumentException("Ejemplar no encontrado: " + codigoEjemplar);
        }
        
        // Verificar que no esté prestado usando el estado
        if (PRESTADO.equals(ejemplar.getEstado())) {
            throw new IllegalStateException("No se puede eliminar un ejemplar que está prestado");
        }
        
        return ejemplarRepository.delete(ejemplar.getIdEjemplar());
    }
    
    /**
     * Obtiene estadísticas del catálogo
     */
    public void mostrarEstadisticas() {
        long totalDocumentos = documentoRepository.findAll().size();
        long totalEjemplares = ejemplarRepository.findAll().size();
        
        long libros = documentoRepository.countByType(LIBRO);
        long revistas = documentoRepository.countByType(REVISTA);
        long tesis = documentoRepository.countByType(TESIS);
        long cds = documentoRepository.countByType(CD);
        
        long ejemplaresDisponibles = ejemplarRepository.countByStatus(DISPONIBLE);
        long ejemplaresPrestados = ejemplarRepository.countByStatus(PRESTADO);
        long ejemplaresDanados = ejemplarRepository.countByStatus(DANADO);
        
        System.out.println("=== ESTADÍSTICAS DEL CATÁLOGO ===");
        System.out.println("Total de documentos: " + totalDocumentos);
        System.out.println("Total de ejemplares: " + totalEjemplares);
        System.out.println("--- Por tipo de documento ---");
        System.out.println("  Libros: " + libros);
        System.out.println("  Revistas: " + revistas);
        System.out.println("  Tesis: " + tesis);
        System.out.println("  CDs: " + cds);
        System.out.println("--- Estado de ejemplares ---");
        System.out.println("  Disponibles: " + ejemplaresDisponibles);
        System.out.println("  Prestados: " + ejemplaresPrestados);
        System.out.println("  Dañados: " + ejemplaresDanados);
        System.out.println("================================");
    }
    
    /**
     * Genera un reporte de documentos más populares (con más ejemplares)
     */
    public void reporteDocumentosPopulares() {
        System.out.println("=== DOCUMENTOS MÁS POPULARES ===");
        documentoRepository.findAll().stream()
            .filter(d -> d.getCantidadEjemplares() > 0)
            .sorted((d1, d2) -> Integer.compare(d2.getCantidadEjemplares(), d1.getCantidadEjemplares()))
            .limit(5)
            .forEach(d -> System.out.println("  " + d.getTitulo() + " - " + d.getCantidadEjemplares() + " ejemplares"));
        System.out.println("================================");
    }
    
    /**
     * Busca documentos por ubicación física
     */
    public List<Documento> buscarDocumentosPorUbicacion(String ubicacion) {
        return documentoRepository.findAll().stream()
            .filter(d -> d.getUbicacionFisica() != null && d.getUbicacionFisica().toLowerCase().contains(ubicacion.toLowerCase()))
            .collect(Collectors.toList());
    }
    
    /**
     * Busca ejemplares por ubicación específica
     */
    public List<Ejemplar> buscarEjemplaresPorUbicacion(String ubicacion) {
        return ejemplarRepository.findByLocation(ubicacion);
    }
    
    /**
     * Obtiene documentos recientemente agregados (últimos 30 días)
     */
    public List<Documento> obtenerDocumentosRecientes() {
        // Esta funcionalidad requeriría un campo fecha_creacion en la base de datos
        // Por ahora, devolvemos todos los documentos
        return documentoRepository.findAll();
    }
    
    /**
     * Verifica si un documento tiene ejemplares disponibles
     */
    public boolean tieneEjemplaresDisponibles(String idDocumento) {
        Documento documento = documentoRepository.findById(idDocumento);
        return documento != null && documento.getEjemplaresDisponibles() > 0;
    }
    
    /**
     * Obtiene la cantidad de ejemplares disponibles de un documento
     */
    public int obtenerCantidadDisponibles(String idDocumento) {
        Documento documento = documentoRepository.findById(idDocumento);
        return documento != null ? documento.getEjemplaresDisponibles() : 0;
    }
}
package es.futurespace.intranet.utils;

import es.futurespace.intranet.entity.proyectos.Ofertas;
import es.futurespace.intranet.entity.proyectos.PrPedido;
import es.futurespace.intranet.entity.proyectos.PrProyectos;
import es.futurespace.intranet.repository.proyectos.OfertasRepository;
import es.futurespace.intranet.utils.logging.FsLogManager;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;


/**
 * Class for create all paths and directories and also save in that path the file given
 */
public class PathCreator {

    private static final String BARRA = System.getProperty("file.separator");//Recoge el tipo de slash dependiendo del entono (Unix o Win).
    private static final String DIRECTORIO_RAIZ = (BARRA.equals("\\")) ? "C:\\Ofertas" : "/Ofertas";

    private static final Logger log = FsLogManager.getLogger(PathCreator.class);
    private static final Logger logError = FsLogManager.getErrorLog();

    private static String rutaFicheroAntiguo;

    private PathCreator() {
    }

    /**
     * Este constructor mueve la posible estructura de carpetas asociada a un proyecto (donde estan los documento de
     * ofertas) al modificar el nombre de un proyecto para que la estructura siga manteniendo su formato.
     * <p>
     * /@param proyectoNuevo
     * /@param proyectoEnBDD
     * /@param ofertasRepository
     */
    public static void updatePath(PrProyectos proyectoNuevo, PrProyectos proyectoEnBDD, OfertasRepository ofertasRepository) throws Exception {

        log.debug("Iniciada actualización de la oferta.");

        String srcUrl = DIRECTORIO_RAIZ + BARRA + proyectoEnBDD.getCliente().getNombre().toUpperCase().charAt(0) + BARRA + proyectoEnBDD.getCliente().getNombre() + BARRA + proyectoEnBDD.getIdProyecto() + "-" + proyectoEnBDD.getNombre() + BARRA;
        String desUrl = DIRECTORIO_RAIZ + BARRA + proyectoNuevo.getCliente().getNombre().toUpperCase().charAt(0) + BARRA + proyectoNuevo.getCliente().getNombre() + BARRA + proyectoNuevo.getIdProyecto() + "-" + proyectoNuevo.getNombre() + BARRA;
        String updUrl = DIRECTORIO_RAIZ + BARRA + proyectoEnBDD.getCliente().getNombre().toUpperCase().charAt(0) + BARRA + proyectoEnBDD.getCliente().getNombre() + BARRA + proyectoEnBDD.getIdProyecto() + "-" + proyectoEnBDD.getNombre() + "_HC" + BARRA;

        File carpetaProyectoAntiguo;
        File carpetaProyectoNuevo;

        //Si ha cambiado el cliente del proyecto, movemos la ruta de la oferta
        if (!proyectoNuevo.getCliente().getIdCliente().equals(proyectoEnBDD.getCliente().getIdCliente())) {
            try {
                carpetaProyectoAntiguo = new File(srcUrl);
                carpetaProyectoNuevo = new File(desUrl);
                //esta variable nos cambia el nombre de la carpeta a XXXX-ABCDE_H
                log.debug("FILE carpetaProyectoAntiguo:\t{}", carpetaProyectoAntiguo);
                log.debug("FILE carpetaProyectoNuevo:\t{}", carpetaProyectoNuevo);
            } catch (NullPointerException npe) {
                log.error("NullPointerException - Error al crear el fichero: \t", npe);
                logError.error("NullPointerException - Error al crear el fichero: \t ", npe);
                throw npe;
            } catch (IllegalArgumentException iae) {
                log.error("IllegalArgumentException - Error al crear el fichero: \t", iae);
                logError.error("IllegalArgumentException - Error al crear el fichero: \t", iae);
                throw iae;
            }

            try {
                if (!carpetaProyectoNuevo.exists()) {
                    carpetaProyectoNuevo.mkdirs();
                }
                if (!carpetaProyectoAntiguo.exists()) {
                    carpetaProyectoAntiguo.mkdirs();
                }

                FileUtils.copyDirectory(carpetaProyectoAntiguo, carpetaProyectoNuevo);
                if (carpetaProyectoAntiguo.renameTo(new File(updUrl))) {
                    log.debug("Creada copia de seguridad en: \t{} ", carpetaProyectoAntiguo.getAbsolutePath());
                }
                log.debug("Copiada la carpeta {} en {}.", srcUrl, desUrl);

                List<Ofertas> oferta = ofertasRepository.findByProyecto(proyectoEnBDD.getIdProyecto());
                String urlNueva = carpetaProyectoNuevo.getAbsolutePath();
                String separador = Pattern.quote(BARRA);
                String atomicBarra = BARRA;

                /* Control temporal anyadido ya que al haber rutas mal formadas (nulas) puede dar error.
                 * Despues de la migracion no deberia hacer falta. */

                for (Ofertas o : oferta) {
                    if (o.getURL() != null) {
                        String[] aux = o.getURL().split(separador);
                        String auxUrl = urlNueva + atomicBarra + aux[aux.length - 3] + atomicBarra + aux[aux.length - 2] + atomicBarra + aux[aux.length - 1];
                        log.debug("Guardado en BBDD la url NUEVA a la oferta modificada: " + auxUrl);
                        ofertasRepository.actualizarUrlOfertaPorIdOferta(o.getIdOferta(), auxUrl);
                    } else {
                        log.debug("Se está intentando mover una oferta que no existe en BBDD (sin ruta asiganada): " + o.toString());
                    }
                }
            } catch (IOException e) {
                log.error("#Carpeta #Copiar ERROR al copiar la carpeta " + proyectoEnBDD.getIdProyecto() + "-" + proyectoEnBDD.getNombre() + " a " + proyectoNuevo.getIdProyecto() + "-" + proyectoNuevo.getNombre());
                log.error("Mensaje de error: {}", e.getMessage());
                throw e;
            }
        }
    }

    /**
     * Se busca el fichero en la ruta indicada en <pre>rutaFicheroAntiguo</pre> y si existe, se le edita y se guarda
     * el nuevo fichero
     *
     * @param rutaFicheroAntiguo Ruta del fichero que se va a actualizar
     * @param bytes              nuevo fichero a guardar
     */
    public static String updateFile(String rutaFicheroAntiguo, String nombreFicheroNuevo, byte[] bytes) throws IOException {
        File ficheroAntiguo = new File(rutaFicheroAntiguo);
        File ficheroEditado = new File(rutaFicheroAntiguo.concat(".edit"));
        File ficheroNuevo = new File(ficheroAntiguo.getParent().concat(BARRA+nombreFicheroNuevo));
        if (ficheroAntiguo.exists()) {
            if (ficheroAntiguo.renameTo(ficheroEditado))
                try (FileOutputStream fos = new FileOutputStream(ficheroNuevo)) {
                    IOUtils.write(bytes, fos);
                }
        }
        return ficheroNuevo.getAbsolutePath();
    }

    /**
     * Método que crea la estructura de directorios para una oferta e inserta el fichero en la ruta corresponsiente
     * <p>
     * desde un fichero externo que pueda ser editable desde fuera del código del proyecto.
     *://docs.oracle.com/javase/8/docs/api/java/io/File.html#mkdirs--
     */
    public static String guardarFichero(String url, byte[] bytes) {
        // La url lleva esta composicion  idProyecto + "@@@"+ nombreCliente(Compañia) + "@@@" + nombreProyecto + "@@@" + nombreArchivo
        String[] pathsURL = url.split("@@@");
        String projectID = pathsURL[0];
        String nombreCliente = pathsURL[1];
        String projectDescription = pathsURL[2];
        String fileName = pathsURL[3];
        Character firstCharRoot = nombreCliente.charAt(0);
        if (projectDescription.contains("/")) {
            Integer index = projectDescription.indexOf('/');
            String projectDescriptionCut = projectDescription.substring(0, index);
            return createDirectoryProject(createDirectory(createDirectory(createDirectory(DIRECTORIO_RAIZ) + (firstCharRoot.toString().toUpperCase())) + nombreCliente) +
                    projectID + "-" + projectDescriptionCut, fileName, bytes, projectID, true);
        }

        return createDirectoryProject(createDirectory(createDirectory(createDirectory(DIRECTORIO_RAIZ) + (firstCharRoot.toString().toUpperCase())) + nombreCliente) +
                projectID + "-" + projectDescription, fileName, bytes, projectID, true);
    }

    /**
     * Método que crea la estructura de directorios para una oferta e inserta el fichero en la ruta corresponsiente
     * <p>
     * desde un fichero externo que pueda ser editable desde fuera del código del proyecto.
     *://docs.oracle.com/javase/8/docs/api/java/io/File.html#mkdirs--
     */
    public static String guardarFichero(PrPedido prPedido, String nombreCliente, byte[] bytes) {
        // La url lleva esta composicion  idProyecto + "@@@"+ nombreCliente(Compañia) + "@@@" + nombreProyecto + "@@@" + nombreArchivo

        String projectDescription = prPedido.getProyecto().getNombre();
        String projectID = prPedido.getIdProyecto().toString();
        String fileName = prPedido.getUri();
        Character firstCharRoot = nombreCliente.charAt(0);

        if (projectDescription.contains("/")) {
            Integer index = projectDescription.indexOf('/');
            String projectDescriptionCut = projectDescription.substring(0, index);
            return createDirectoryProject(createDirectory(createDirectory(createDirectory(DIRECTORIO_RAIZ) + (firstCharRoot.toString().toUpperCase())) + nombreCliente) +
                    projectID + "-" + projectDescriptionCut, fileName, bytes, projectID, false);
        }

        return createDirectoryProject(createDirectory(createDirectory(createDirectory(DIRECTORIO_RAIZ) + (firstCharRoot.toString().toUpperCase())) + nombreCliente) +
                projectID + "-" + projectDescription, fileName, bytes, projectID, false);
    }


    // Estas listas de subDirectories* son los que se van a crear dentro de cada proyecto
    // Para entender mejor como funcionan leer la documentación existente en el drive asociado a los directorios
    // subDirectoriesPrincipal es el directorio principal dentro de cada proyecto, y dentro de este asignado a cada digito se introduce sus subDirectoy asignado
    // para el directorio 20, su subDirectory seria el subDirectory2
//    Se modifica el nombre de los ficheros, porque ahora si que permiten caracteres especiales
//    propios del castellano
    private static final String[] subDirectoriesPrincipal = new String[]
            {"10 Inicio Proyecto",
//                    "20 Confecci_n de la Oferta",
                    "20 Confección de la Oferta",
//                    "30 Definici_n de Producto",
                    "30 Definición de Producto",
//                    "40 Dise_o de Alto Nivel",
                    "40 Diseño de Alto Nivel",
//                    "50 Dise_o Detallado y Realizaci_n",
                    "50 Diseño Detallado y Realización",
                    "70 Pruebas de Sistema",
                    "80 Soporte en Campo",
                    "90 Fin de Proyecto",
                    "Fuera de Fases"
            };

    private static final String[] subDirectory1 = new String[]
            {"10 Documento no Oficial",
//                    "11 An_lisis de Viabilidad"
                    "11 Análisis de Viabilidad"
            };

    private static final String[] subDirectory2 = new String[]
            {"20 Documento no Oficial",
//                    "21 Propuesta T_cnica-Oferta",
                    "21 Propuesta Técnica-Oferta",
                    "22 Informe especificado en MDGP",
//                    "23 Plan de Calidad-Planificaci_n detallada",
                    "23 Plan de Calidad-Planificación detallada",
                    "24 Peticion de RRHH",
                    "25 PrPedido de Cliente"};

    private static final String[] subDirectory3 = new String[]
            {"30 Documento no oficial",
//                    "31 Especificaci_n de Requisitos del Producto (Proyecto de Desarrollo)",
                    "31 Especificación de Requisitos del Producto (Proyecto de Desarrollo)",
                    "32 Informe o Plan especificado en MDGP",
//                    "34 Documentaci_n del Estudio (Proyecto de Estudio)",
                    "34 Documentación del Estudio (Proyecto de Estudio)",
//                    "35 Documentaci_n de Consultoria",
                    "35 Documentación de Consultoria",
//                    "36 Documentos de An_lisis"
                    "36 Documentos de Análisis"
            };

    private static final String[] subDirectory4 = new String[]
            {"40 Documentaci_n no oficial",
                    "41 Arquitectura de Sistema",
                    "43 Arquitectura de Software",
//                    "45 Especifiaci_n de los Componentes",
                    "45 Especifiación de los Componentes",
                    "47 Plan de Pruebas del Sistema",
                    "49 Informe o Plan especificado en MDGP"
            };

    private static final String[] subDirectory5 = new String[]
            {"50 Documento no oficial",
//                    "51 Dise_o Detallado de Componentes",
                    "51 Diseño Detallado de Componentes",
                    "52 Informe o Plan especificado en MDGP",
                    "53 Informe de Pruebas Unitarias",
//                    "54 Especificaci_n de Casos de Prueba",
                    "54 Especificación de Casos de Prueba",
//                    "55 Dise_o Detallado de Componentes(continuaci_n)"
                    "55 Diseñoo Detallado de Componentes(continuación)"
            };

    private static final String[] subDirectory7 = new String[]
            {"70 Documento no oficial",
                    "71 Informe de Pruebas de Sistema",
                    "72 Informe o Plan especificado en MDGP"};

    private static final String[] subDirectory8 = new String[]
            {"80 Documento no oficial",
                    "82 Informe o Plan especificado en MDGP",
//                    "83 Documento de Instalaci_n",
                    "83 Documento de Instalación",
//                    "84 Documento de Operaci_n y Mantenimiento",
                    "84 Documento de Operación y Mantenimiento",
                    "85 Manual de Usuario"
            };

    private static final String[] subDirectory9 = new String[]
            {"90 Documento no oficial",
//                    "91 Hist_rico del Proyecto"
                    "91 Histórico del Proyecto"
            };

    private static final String[] subDirectory10 = new String[]
            {"95 Documentos no pertenecientes a fases de proyecto",
                    "96 Actas de reuniones con cliente (de cualquier fase de proyecto)"};


    //Crea el directorio a partir del string dado comprobando si existe o no
    private static String createDirectory(String directory) {
        try {
            File directoryRoot = new File(directory);
            if (!directoryRoot.exists()) {
                if (!directoryRoot.isDirectory()) {
                    directoryRoot.mkdir();
                }
            }
        } catch (Exception se) {
            log.error("No se tienen permisos de escritura.\t{}", se.getMessage());
        }
        return directory + BARRA;
    }

    //Crea el directorio a partir del string dado comprobando si existe o no, y creando los subdirectorios para el proyecto dado, y en la carpeta 20.../21... crea
    // el documento si no existe.
    private static String createDirectoryProject(String directory, String fileName, byte[] bytes, String projectId,
                                                 boolean esOferta) {

        boolean creado = true;

        String[] proyectInfo = {directory, projectId, fileName};

        try {
            File directoryRoot = new File(directory);
            if (!directoryRoot.exists()) {
                if (!directoryRoot.isDirectory()) {
                    creado = creado && directoryRoot.mkdir();
                }
            }
            // Creamos el subdirectorio principal dentro del proyecto y lo recorremos
            for (int i = 0; i <= subDirectoriesPrincipal.length - 1; i++) {
                File directorio = new File(directory + BARRA + subDirectoriesPrincipal[i]);
                if (!directorio.exists()) {
                    if (!directorio.isDirectory()) {
                        creado = creado && directorio.mkdir();

                    }
                }
                /*Se puede mejorar creando un fichero externo de directorios y crearlos todos con un for*/
                // Con este switch elegimos para cada directorio principal su lista de subdirectorios a crear
                switch (i) {
                    case 0:
                        creado = creado && createFolder(subDirectory1, proyectInfo, bytes, i, esOferta);
                        break;
                    case 1:
                        creado = creado && createFolder(subDirectory2, proyectInfo, bytes, i, esOferta);
                        break;
                    case 2:
                        creado = creado && createFolder(subDirectory3, proyectInfo, bytes, i, esOferta);
                        break;
                    case 3:
                        creado = creado && createFolder(subDirectory4, proyectInfo, bytes, i, esOferta);
                        break;
                    case 4:
                        creado = creado && createFolder(subDirectory5, proyectInfo, bytes, i, esOferta);
                        break;
                    case 5:
                        creado = creado && createFolder(subDirectory7, proyectInfo, bytes, i, esOferta);
                        break;
                    case 6:
                        creado = creado && createFolder(subDirectory8, proyectInfo, bytes, i, esOferta);
                        break;
                    case 7:
                        creado = creado && createFolder(subDirectory9, proyectInfo, bytes, i, esOferta);
                        break;
                    case 8:
                        creado = creado && createFolder(subDirectory10, proyectInfo, bytes, i, esOferta);
                        break;
                    default:
                        break;
                }
            }
        } catch (SecurityException se) {
            log.error("No se tienen permisos de escritura.\t{}", se.getMessage());
        }

        if (!creado) {
            String msg = "No se ha podido crear el directorio del fichero.";
            log.error(msg);
            throw new SecurityException(msg);
        }

        if (esOferta)
            return directory + BARRA + subDirectoriesPrincipal[1] + BARRA + subDirectory2[1] + BARRA + fileName;
        else
            return directory + BARRA + subDirectoriesPrincipal[1] + BARRA + subDirectory2[5] + BARRA + fileName;
    }

    /**
     * Construye una carpeta en la ruta esecificada.
     * Cuando la carpeta sea la 21, inserta el archivo correspondiente a la oferta.
     *
     * @param subDirectory Estructura de carpetas del nivel 2
     * @param proyectInfo  Información necesaria del proyecto  <i>{directory, projectId, fileName}</i>
     * @param bytes        Archivo a guardar
     * @param i            rama del nivel 1
     * @param esOferta     booleano para discriminar si es oferta(true) o pedido(false)
     */
    private static boolean createFolder(String[] subDirectory, String[] proyectInfo, byte[] bytes, int i,
                                        boolean esOferta) {
        boolean creado = true;
        try {
            for (String nombre : subDirectory) {
                File subDirectorioNuevo = new File(proyectInfo[0] + BARRA + subDirectoriesPrincipal[i] + BARRA + nombre);
                if (!subDirectorioNuevo.exists() && !subDirectorioNuevo.isDirectory()) {
                    creado = creado && subDirectorioNuevo.mkdir();
                }
                // Aqui comprobamos que estamos en el subdirectorio /21... que es donde se guarda el documento de las ofertas
                if (nombre.substring(0, 2).equals("21") && esOferta) { // obtenemos el 1 de la ruta /21... para verificar esa ruta
                    grabarFichero(proyectInfo[0] + BARRA + subDirectoriesPrincipal[i] + BARRA + nombre + BARRA + proyectInfo[2], bytes);
                }
                // Aqui comprobamos que estamos en el subdirectorio /25... que es donde se guarda el documento de las ofertas
                if (nombre.substring(0, 2).equals("25") && !esOferta) { // obtenemos el 1 de la ruta /25... para verificar esa ruta
                    grabarFichero(proyectInfo[0] + BARRA + subDirectoriesPrincipal[i] + BARRA + nombre + BARRA + proyectInfo[2], bytes);
                }
            }
        } catch (FileNotFoundException fnfe) {
            log.error("Error al tratar de subir una oferta.\nArchivo no encontrado: \t{}", fnfe.getMessage());
            throw new SecurityException("No se ha podido escribir el fichero");
        } catch (IOException ioe) {
            log.error("Error al tratar de subir una oferta.\nError en IO Pipe: \t{}", ioe.getMessage());
        } catch (SecurityException se) {
            String msg = se.getMessage() + "\tNo se tienen permisos de escritura.";
            log.error(msg);
            throw new SecurityException(msg);
        }

        return creado;
    }

    private static void grabarFichero(String ruta, byte[] bytes) throws IOException {
        File ficheroSalida = new File(ruta);
        try (FileOutputStream fos = new FileOutputStream(ficheroSalida)) {
            IOUtils.write(bytes, fos);
        }

        log.info("Fichero subido {} con nombre {}", ficheroSalida.getParent(), ficheroSalida.getName());
    }
}

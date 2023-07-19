package es.futurespace.intranet.utils;

import es.futurespace.intranet.entity.proyectos.PrPedidos;
import es.futurespace.intranet.utils.constants.LogConstants;
import es.futurespace.intranet.utils.constants.DirectorioConstants;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;


/**
 * Class for create all paths and directories and also save in that path the file given
 */
@Log4j2
public class PathCreator {

    private static final String BARRA = System.getProperty("file.separator");//Recoge el tipo de slash dependiendo del entono (Unix o Win).
    private static final String DIRECTORIO_RAIZ = (BARRA.equals("\\")) ? "C:\\PrOfertas" : "/PrOfertas";

    private PathCreator() {}

    /**
     * Método que crea la estructura de directorios para una oferta e inserta el fichero en la ruta corresponsiente
     * <p>
     * desde un fichero externo que pueda ser editable desde fuera del código del proyecto.
     * ://docs.oracle.com/javase/8/docs/api/java/io/File.html#mkdirs--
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
     * ://docs.oracle.com/javase/8/docs/api/java/io/File.html#mkdirs--
     */
    public static String guardarFichero(PrPedidos prPedidos, String nombreCliente, byte[] bytes) {
        // La url lleva esta composicion  idProyecto + "@@@"+ nombreCliente(Compañia) + "@@@" + nombreProyecto + "@@@" + nombreArchivo

        String projectDescription = prPedidos.getProyecto().getNombre();
        String projectID = prPedidos.getIdProyecto().toString();
        String fileName = prPedidos.getUri();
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
            {DirectorioConstants.PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_10,
//                    "20 Confecci_n de la Oferta",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_20,
//                    "30 Definici_n de Producto",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_30,
//                    "40 Dise_o de Alto Nivel",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_40,
//                    "50 Dise_o Detallado y Realizaci_n",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_50,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_70,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_80,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_90,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY_PRINCIPAL_FUERA
            };

    private static final String[] subDirectory1 = new String[]
            {DirectorioConstants.PATHCREATOR_SUB_DIRECTORY1_10,
//                    "11 An_lisis de Viabilidad"
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY1_11
            };

    private static final String[] subDirectory2 = new String[]
            {DirectorioConstants.PATHCREATOR_SUB_DIRECTORY2_20,
//                    "21 Propuesta T_cnica-Oferta",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY2_21,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY2_22,
//                    "23 Plan de Calidad-Planificaci_n detallada",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY2_23,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY2_24,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY2_25};

    private static final String[] subDirectory3 = new String[]
            {DirectorioConstants.PATHCREATOR_SUB_DIRECTORY3_30,
//                    "31 Especificaci_n de Requisitos del Producto (Proyecto de Desarrollo)",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY3_31,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY3_32,
//                    "34 Documentaci_n del Estudio (Proyecto de Estudio)",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY3_34,
//                    "35 Documentaci_n de Consultoria",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY3_35,
//                    "36 Documentos de An_lisis"
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY3_36
            };

    private static final String[] subDirectory4 = new String[]
            {DirectorioConstants.PATHCREATOR_SUB_DIRECTORY4_40,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY4_41,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY4_43,
//                    "45 Especifiaci_n de los Componentes",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY4_45,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY4_47,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY4_49
            };

    private static final String[] subDirectory5 = new String[]
            {DirectorioConstants.PATHCREATOR_SUB_DIRECTORY5_50,
//                    "51 Dise_o Detallado de Componentes",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY5_51,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY5_52,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY5_53,
//                    "54 Especificaci_n de Casos de Prueba",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY5_54,
//                    "55 Dise_o Detallado de Componentes(continuaci_n)"
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY5_55
            };

    private static final String[] subDirectory7 = new String[]
            {DirectorioConstants.PATHCREATOR_SUB_DIRECTORY7_70,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY7_71,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY7_72};

    private static final String[] subDirectory8 = new String[]
            {DirectorioConstants.PATHCREATOR_SUB_DIRECTORY8_80,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY8_82,
//                    "83 Documento de Instalaci_n",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY8_83,
//                    "84 Documento de Operaci_n y Mantenimiento",
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY8_84,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY8_85
            };

    private static final String[] subDirectory9 = new String[]
            {DirectorioConstants.PATHCREATOR_SUB_DIRECTORY9_90,
//                    "91 Hist_rico del Proyecto"
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY9_91
            };

    private static final String[] subDirectory10 = new String[]
            {DirectorioConstants.PATHCREATOR_SUB_DIRECTORY10_95,
                    DirectorioConstants.PATHCREATOR_SUB_DIRECTORY10_96};


    //Crea el directorio a partir del string dado comprobando si existe o no
    private static String createDirectory(String directory) {
        try {
            File directoryRoot = new File(directory);
            if (!directoryRoot.exists() && !directoryRoot.isDirectory()) {
                directoryRoot.mkdir();
            }
        } catch (Exception se) {
            log.error(LogConstants.LOG_ERROR_NO_PERMISOS_ESCRITURA, se.getMessage());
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
            if (!directoryRoot.exists() && !directoryRoot.isDirectory()) {
                creado = creado && directoryRoot.mkdir();
            }
            // Creamos el subdirectorio principal dentro del proyecto y lo recorremos
            for (int i = 0; i <= subDirectoriesPrincipal.length - 1; i++) {
                File directorio = new File(directory + BARRA + subDirectoriesPrincipal[i]);
                if (!directorio.exists() && !directorio.isDirectory()) {
                    creado = creado && directorio.mkdir();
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
            log.error(LogConstants.LOG_ERROR_NO_PERMISOS_ESCRITURA, se.getMessage());
        }

        if (!creado) {
            String msg = LogConstants.LOG_ERROR_CREAR_DIRECTORIO;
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
                if (nombre.startsWith("21") && esOferta) { // obtenemos el 1 de la ruta /21... para verificar esa ruta
                    grabarFichero(proyectInfo[0] + BARRA + subDirectoriesPrincipal[i] + BARRA + nombre + BARRA + proyectInfo[2], bytes);
                }
                // Aqui comprobamos que estamos en el subdirectorio /25... que es donde se guarda el documento de las ofertas
                if (nombre.startsWith("25") && !esOferta) { // obtenemos el 1 de la ruta /25... para verificar esa ruta
                    grabarFichero(proyectInfo[0] + BARRA + subDirectoriesPrincipal[i] + BARRA + nombre + BARRA + proyectInfo[2], bytes);
                }
            }
        } catch (FileNotFoundException fnfe) {
            log.error(LogConstants.LOG_ERROR_SUBIR_OFERTA_NOT_FOUND, fnfe.getMessage());
            throw new SecurityException(DirectorioConstants.ERROR_PATHCREATOR_FICHERO);
        } catch (IOException ioe) {
            log.error(LogConstants.LOG_ERROR_SUBIR_OFERTA_IO_PIPE, ioe.getMessage());
        } catch (SecurityException se) {
            String msg = se.getMessage() + DirectorioConstants.ERROR_PATHCREATOR_ESCRITURA;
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

        log.info(LogConstants.LOG_FICHERO_SUBIDO_NOMBRE, ficheroSalida.getParent(), ficheroSalida.getName());
    }
}

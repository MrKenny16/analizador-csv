import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;

public class Configuracion {

    private static final String RUTA_PROPIEDADES = "config/application.properties";

    private final String[] argumentos;
    private String archivo;
    private String separador;
    private String directorioSalida;
    private boolean mostrarDetalles;
    private int maxRegistros;

    private String origenArchivo;
    private String origenSeparador;
    private String origenDirectorioSalida;
    private String origenMostrarDetalles;
    private String origenMaxRegistros;
    private boolean propiedadesCargadas;

    public Configuracion(String[] args) {
        this.argumentos = args != null ? args.clone() : new String[0];
        cargarConfiguracion();
    }

    public void cargarConfiguracion() {
        archivo = "datos/datos.csv";
        separador = ",";
        directorioSalida = "salida";
        mostrarDetalles = false;
        maxRegistros = 100;

        origenArchivo = "Valor predeterminado";
        origenSeparador = "Valor predeterminado";
        origenDirectorioSalida = "Valor predeterminado";
        origenMostrarDetalles = "Valor predeterminado";
        origenMaxRegistros = "Valor predeterminado";

        Properties propiedades = cargarPropiedades();

        String propArchivo = propiedades.getProperty("archivo");
        if (propArchivo != null && !propArchivo.trim().isEmpty()) {
            archivo = propArchivo.trim();
            origenArchivo = "Archivo properties";
        }

        String propSeparador = propiedades.getProperty("separador");
        if (propSeparador != null && !propSeparador.isEmpty()) {
            separador = propSeparador;
            origenSeparador = "Archivo properties";
        }

        String propSalida = propiedades.getProperty("directorioSalida");
        if (propSalida != null && !propSalida.trim().isEmpty()) {
            directorioSalida = propSalida.trim();
            origenDirectorioSalida = "Archivo properties";
        }

        String propDetalles = propiedades.getProperty("mostrarDetalles");
        if (propDetalles != null && !propDetalles.trim().isEmpty()) {
            mostrarDetalles = Boolean.parseBoolean(propDetalles.trim());
            origenMostrarDetalles = "Archivo properties";
        }

        String propMax = propiedades.getProperty("maxRegistros");
        if (propMax != null && !propMax.trim().isEmpty()) {
            try {
                int parsed = Integer.parseInt(propMax.trim());
                if (parsed > 0) {
                    maxRegistros = parsed;
                    origenMaxRegistros = "Archivo properties";
                } else {
                    System.out.println("Aviso: maxRegistros debe ser mayor a 0. Se usara valor predeterminado (100).");
                }
            } catch (NumberFormatException e) {
                System.out.println("Aviso: maxRegistros no es un numero valido ('" + propMax + "'). Se usara valor predeterminado (100).");
            }
        }

        String envSeparador = System.getenv("CSV_SEPARATOR");
        if (envSeparador != null && !envSeparador.isEmpty()) {
            separador = envSeparador;
            origenSeparador = "Variable de ambiente (CSV_SEPARATOR)";
        }

        String envSalida = System.getenv("ANALIZADOR_OUTPUT");
        if (envSalida != null && !envSalida.trim().isEmpty()) {
            directorioSalida = envSalida.trim();
            origenDirectorioSalida = "Variable de ambiente (ANALIZADOR_OUTPUT)";
        }

        if (argumentos.length >= 1 && !argumentos[0].trim().isEmpty()) {
            archivo = argumentos[0].trim();
            origenArchivo = "Argumento de linea de comandos (args[0])";
        }

        if (argumentos.length >= 2 && !argumentos[1].isEmpty()) {
            separador = argumentos[1];
            origenSeparador = "Argumento de linea de comandos (args[1])";
        }

        if (argumentos.length >= 3 && !argumentos[2].trim().isEmpty()) {
            directorioSalida = argumentos[2].trim();
            origenDirectorioSalida = "Argumento de linea de comandos (args[2])";
        }
    }

    private Properties cargarPropiedades() {
        Properties propiedades = new Properties();
        propiedadesCargadas = false;

        try (FileInputStream entrada = new FileInputStream(RUTA_PROPIEDADES)) {
            propiedades.load(entrada);
            propiedadesCargadas = true;
        } catch (IOException e) {
            System.out.println("Archivo de configuracion no disponible (" + RUTA_PROPIEDADES + "). Se utilizara configuracion predeterminada.");
        }

        return propiedades;
    }

    public boolean guardarPropiedades() {
        File archivoConfig = new File(RUTA_PROPIEDADES);
        File carpetaPadre = archivoConfig.getParentFile();
        if (carpetaPadre != null && !carpetaPadre.exists()) {
            carpetaPadre.mkdirs();
        }

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivoConfig))) {
            escritor.write("archivo=" + archivo);
            escritor.newLine();
            escritor.write("separador=" + separador);
            escritor.newLine();
            escritor.write("directorioSalida=" + directorioSalida);
            escritor.newLine();
            escritor.write("mostrarDetalles=" + mostrarDetalles);
            escritor.newLine();
            escritor.write("maxRegistros=" + maxRegistros);
            escritor.newLine();
            propiedadesCargadas = true;
            return true;
        } catch (IOException e) {
            System.out.println("Error al guardar el archivo de propiedades: " + e.getMessage());
            return false;
        }
    }

    public String[] getArgumentos() {
        return argumentos.clone();
    }

    public String getArchivo() {
        return archivo;
    }

    public void setArchivo(String archivo) {
        this.archivo = archivo;
        this.origenArchivo = "Modificado interactivamente";
    }

    public String getSeparador() {
        return separador;
    }

    public void setSeparador(String separador) {
        this.separador = separador;
        this.origenSeparador = "Modificado interactivamente";
    }

    public String getDirectorioSalida() {
        return directorioSalida;
    }

    public void setDirectorioSalida(String directorioSalida) {
        this.directorioSalida = directorioSalida;
        this.origenDirectorioSalida = "Modificado interactivamente";
    }

    public boolean isMostrarDetalles() {
        return mostrarDetalles;
    }

    public void setMostrarDetalles(boolean mostrarDetalles) {
        this.mostrarDetalles = mostrarDetalles;
        this.origenMostrarDetalles = "Modificado interactivamente";
    }

    public int getMaxRegistros() {
        return maxRegistros;
    }

    public void setMaxRegistros(int maxRegistros) {
        this.maxRegistros = maxRegistros;
        this.origenMaxRegistros = "Modificado interactivamente";
    }

    public String getOrigenArchivo() {
        return origenArchivo;
    }

    public String getOrigenSeparador() {
        return origenSeparador;
    }

    public String getOrigenDirectorioSalida() {
        return origenDirectorioSalida;
    }

    public String getOrigenMostrarDetalles() {
        return origenMostrarDetalles;
    }

    public String getOrigenMaxRegistros() {
        return origenMaxRegistros;
    }

    public boolean isPropiedadesCargadas() {
        return propiedadesCargadas;
    }

    public String getRutaPropiedades() {
        return RUTA_PROPIEDADES;
    }

    public static String[] simularPrecedencia(String valorDefecto, String valorProperties, String valorAmbiente, String valorArgumento) {
        String ganador = valorDefecto;
        String fuente = "Valor predeterminado";

        if (valorProperties != null && !valorProperties.isEmpty()) {
            ganador = valorProperties;
            fuente = "Archivo properties";
        }
        if (valorAmbiente != null && !valorAmbiente.isEmpty()) {
            ganador = valorAmbiente;
            fuente = "Variable de ambiente";
        }
        if (valorArgumento != null && !valorArgumento.isEmpty()) {
            ganador = valorArgumento;
            fuente = "Argumento de linea de comandos";
        }

        return new String[] { ganador, fuente };
    }
}

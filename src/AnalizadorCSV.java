import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.regex.Pattern;

public class AnalizadorCSV {

    public static void main(String[] args) {
        Configuracion configuracion = new Configuracion(args);
        Scanner scanner = new Scanner(System.in);

        System.out.println("==================================================");
        System.out.println("   ANALIZADOR CSV - AMBIENTE DE EJECUCION JAVA");
        System.out.println("==================================================");
        mostrarResumenInicial(configuracion);

        boolean ejecutando = true;
        while (ejecutando) {
            mostrarMenu();
            System.out.print("Seleccione una opcion: ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String opcion = scanner.nextLine().trim();

            switch (opcion) {
                case "1":
                    mostrarConfiguracionDetallada(configuracion);
                    break;
                case "2":
                    mostrarArgumentos(configuracion.getArgumentos());
                    break;
                case "3":
                    consultarVariablesAmbiente(scanner);
                    break;
                case "4":
                    analizarArchivoCSV(configuracion, scanner);
                    break;
                case "5":
                    modificarConfiguracion(configuracion, scanner);
                    break;
                case "6":
                    ejecutarSimuladorPrecedencia(scanner);
                    break;
                case "7":
                    crearArchivoCSV(configuracion, scanner);
                    break;
                case "8":
                    configuracion.cargarConfiguracion();
                    System.out.println("\nConfiguracion recargada desde las fuentes originales.");
                    mostrarResumenInicial(configuracion);
                    break;
                case "0":
                    ejecutando = false;
                    System.out.println("Saliendo de AnalizadorCSV. Hasta pronto.");
                    break;
                default:
                    System.out.println("Opcion no valida. Ingrese un numero del 0 al 8.");
                    break;
            }
        }

        scanner.close();
    }

    private static void mostrarResumenInicial(Configuracion configuracion) {
        System.out.println("Configuracion de la aplicacion:");
        System.out.println("  Archivo          : " + configuracion.getArchivo());
        System.out.println("  Separador        : " + configuracion.getSeparador());
        System.out.println("  Directorio salida: " + configuracion.getDirectorioSalida());
        System.out.println("  Mostrar detalles : " + configuracion.isMostrarDetalles());
        System.out.println("  Max registros    : " + configuracion.getMaxRegistros());
    }

    private static void mostrarMenu() {
        System.out.println("\n--------------------------------------------------");
        System.out.println("                 MENU INTERACTIVO");
        System.out.println("--------------------------------------------------");
        System.out.println("1. Ver configuracion actual y origen de precedencia");
        System.out.println("2. Ver argumentos de linea de comandos recibidos");
        System.out.println("3. Consultar variables de ambiente y credenciales");
        System.out.println("4. Procesar archivo CSV y generar reporte");
        System.out.println("5. Modificar configuracion (memoria / .properties)");
        System.out.println("6. Simulador interactivo de precedencia");
        System.out.println("7. Crear o agregar datos a un archivo CSV");
        System.out.println("8. Recargar configuracion desde fuentes originales");
        System.out.println("0. Salir");
        System.out.println("--------------------------------------------------");
    }

    private static void mostrarConfiguracionDetallada(Configuracion configuracion) {
        System.out.println("\n=== CONFIGURACION ACTUAL Y PRECEDENCIA ===");
        System.out.println("Jerarquia (mayor a menor prioridad):");
        System.out.println("  1) Argumentos de linea de comandos");
        System.out.println("  2) Variables de ambiente (CSV_SEPARATOR, ANALIZADOR_OUTPUT)");
        System.out.println("  3) Archivo properties (" + configuracion.getRutaPropiedades() + ")");
        System.out.println("  4) Valores predeterminados");
        System.out.println();
        System.out.println("Estado de " + configuracion.getRutaPropiedades() + ": "
                + (configuracion.isPropiedadesCargadas() ? "Cargado" : "No disponible"));
        System.out.println();
        System.out.printf("%-18s | %-22s | %s%n", "Parametro", "Valor activo", "Origen");
        System.out.println("-------------------+------------------------+----------------------------------------");
        System.out.printf("%-18s | %-22s | %s%n", "archivo", configuracion.getArchivo(), configuracion.getOrigenArchivo());
        System.out.printf("%-18s | %-22s | %s%n", "separador", configuracion.getSeparador(), configuracion.getOrigenSeparador());
        System.out.printf("%-18s | %-22s | %s%n", "directorioSalida", configuracion.getDirectorioSalida(), configuracion.getOrigenDirectorioSalida());
        System.out.printf("%-18s | %-22s | %s%n", "mostrarDetalles", configuracion.isMostrarDetalles(), configuracion.getOrigenMostrarDetalles());
        System.out.printf("%-18s | %-22s | %s%n", "maxRegistros", configuracion.getMaxRegistros(), configuracion.getOrigenMaxRegistros());
    }

    private static void mostrarArgumentos(String[] args) {
        System.out.println("\n=== ARGUMENTOS DE LINEA DE COMANDOS ===");
        System.out.println("Numero de argumentos: " + args.length);
        if (args.length == 0) {
            System.out.println("No se proporcionaron argumentos al iniciar.");
            System.out.println("Uso sugerido: java -cp src AnalizadorCSV <archivo.csv> [separador] [directorioSalida]");
        } else {
            for (int i = 0; i < args.length; i++) {
                System.out.println("args[" + i + "] = \"" + args[i] + "\"");
            }
        }
    }

    private static void consultarVariablesAmbiente(Scanner scanner) {
        System.out.println("\n=== VARIABLES DE AMBIENTE ===");
        mostrarVariable("JAVA_HOME", false);
        mostrarVariable("ANALIZADOR_OUTPUT", false);
        mostrarVariable("CSV_SEPARATOR", false);
        System.out.println("\nCredenciales externas (sin almacenar en codigo fuente):");
        mostrarVariable("DB_USER", false);
        mostrarVariable("DB_PASSWORD", true);

        String salidaConDefecto = System.getenv().getOrDefault("ANALIZADOR_OUTPUT", "salida");
        System.out.println("\nValor efectivo de ANALIZADOR_OUTPUT con respaldo predeterminado: " + salidaConDefecto);

        System.out.print("\nDesea consultar otra variable de ambiente? (escriba el nombre o Enter para volver): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String nombre = scanner.nextLine().trim();
        if (!nombre.isEmpty()) {
            String valor = System.getenv(nombre);
            if (valor == null) {
                System.out.println(nombre + " = No definida (null)");
            } else {
                System.out.println(nombre + " = " + valor);
            }
        }
    }

    private static void mostrarVariable(String nombre, boolean sensible) {
        String valor = System.getenv(nombre);
        if (valor == null) {
            System.out.println("  " + nombre + " = No definida (null)");
        } else if (sensible) {
            System.out.println("  " + nombre + " = ******** (definida, oculta por seguridad)");
        } else {
            System.out.println("  " + nombre + " = " + valor);
        }
    }

    private static void analizarArchivoCSV(Configuracion configuracion, Scanner scanner) {
        System.out.println("\n=== PROCESAMIENTO DE ARCHIVO CSV ===");
        File archivo = new File(configuracion.getArchivo());
        if (!archivo.exists() || !archivo.isFile()) {
            System.out.println("No se encontro el archivo: " + configuracion.getArchivo());
            return;
        }

        String separador = configuracion.getSeparador();
        int maxRegistros = configuracion.getMaxRegistros();
        boolean mostrarDetalles = configuracion.isMostrarDetalles();

        List<Double> valoresNumericos = new ArrayList<>();
        List<String> detallesFilas = new ArrayList<>();
        String encabezados = null;
        int filasLeidas = 0;
        int registrosProcesados = 0;
        int valoresNoNumericos = 0;
        boolean limiteAlcanzado = false;

        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            String linea;
            boolean primeraLineaNoVacia = true;

            while ((linea = lector.readLine()) != null) {
                String limpia = linea.trim();
                if (limpia.isEmpty()) {
                    continue;
                }
                filasLeidas++;
                String[] partes = limpia.split(Pattern.quote(separador), -1);

                if (primeraLineaNoVacia) {
                    primeraLineaNoVacia = false;
                    if (!contieneNumero(partes)) {
                        encabezados = limpia;
                        continue;
                    }
                }

                if (registrosProcesados >= maxRegistros) {
                    limiteAlcanzado = true;
                    break;
                }

                registrosProcesados++;
                List<Double> numerosFila = new ArrayList<>();
                for (String parte : partes) {
                    String dato = parte.trim();
                    if (dato.isEmpty()) {
                        continue;
                    }
                    try {
                        double numero = Double.parseDouble(dato);
                        valoresNumericos.add(numero);
                        numerosFila.add(numero);
                    } catch (NumberFormatException e) {
                        valoresNoNumericos++;
                    }
                }

                detallesFilas.add("Registro #" + registrosProcesados + ": " + limpia + " -> Numericos: " + numerosFila);
            }
        } catch (IOException e) {
            System.out.println("Error al leer el archivo CSV: " + e.getMessage());
            return;
        }

        StringBuilder reporte = new StringBuilder();
        reporte.append("Reporte de Analisis CSV\n");
        reporte.append("Fecha: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        reporte.append("Archivo: ").append(configuracion.getArchivo()).append("\n");
        reporte.append("Separador: ").append(separador).append("\n");
        reporte.append("Limite maxRegistros: ").append(maxRegistros).append("\n");
        if (encabezados != null) {
            reporte.append("Encabezado detectado: ").append(encabezados).append("\n");
        }
        reporte.append("Lineas no vacias leidas: ").append(filasLeidas).append("\n");
        reporte.append("Registros procesados: ").append(registrosProcesados).append("\n");
        if (limiteAlcanzado) {
            reporte.append("Nota: Se alcanzo el limite configurado de maxRegistros.\n");
        }
        reporte.append("Valores numericos encontrados: ").append(valoresNumericos.size()).append("\n");
        reporte.append("Celdas no numericas omitidas: ").append(valoresNoNumericos).append("\n");

        if (!valoresNumericos.isEmpty()) {
            double suma = 0;
            double minimo = valoresNumericos.get(0);
            double maximo = valoresNumericos.get(0);

            for (double v : valoresNumericos) {
                suma += v;
                if (v < minimo) {
                    minimo = v;
                }
                if (v > maximo) {
                    maximo = v;
                }
            }
            double promedio = suma / valoresNumericos.size();

            reporte.append("\n--- Estadisticas ---\n");
            reporte.append(String.format(Locale.US, "Suma     : %.2f%n", suma));
            reporte.append(String.format(Locale.US, "Promedio : %.2f%n", promedio));
            reporte.append(String.format(Locale.US, "Minimo   : %.2f%n", minimo));
            reporte.append(String.format(Locale.US, "Maximo   : %.2f%n", maximo));
        } else {
            reporte.append("\nNo se encontraron datos numericos para calcular estadisticas.\n");
        }

        if (mostrarDetalles && !detallesFilas.isEmpty()) {
            reporte.append("\n--- Detalle de registros ---\n");
            for (String detalle : detallesFilas) {
                reporte.append("  ").append(detalle).append("\n");
            }
        }

        System.out.println();
        System.out.print(reporte);

        System.out.print("\nDesea guardar este reporte en '" + configuracion.getDirectorioSalida() + "'? (s/n): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String respuesta = scanner.nextLine().trim().toLowerCase();
        if (respuesta.equals("s") || respuesta.equals("si")) {
            guardarReporte(configuracion, archivo.getName(), reporte.toString());
        }
    }

    private static boolean contieneNumero(String[] partes) {
        for (String parte : partes) {
            try {
                Double.parseDouble(parte.trim());
                return true;
            } catch (NumberFormatException ignored) {
            }
        }
        return false;
    }

    private static void guardarReporte(Configuracion configuracion, String nombreArchivoOrigen, String contenido) {
        File directorio = new File(configuracion.getDirectorioSalida());
        if (!directorio.exists() && !directorio.mkdirs()) {
            System.out.println("No fue posible crear el directorio de salida: " + directorio.getPath());
            return;
        }

        String nombreBase = nombreArchivoOrigen.replaceAll("\\.[^.]+$", "");
        String marcaTiempo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        File archivoSalida = new File(directorio, "reporte_" + nombreBase + "_" + marcaTiempo + ".txt");

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivoSalida))) {
            escritor.write(contenido);
            System.out.println("Reporte guardado correctamente en: " + archivoSalida.getPath());
        } catch (IOException e) {
            System.out.println("Error al guardar el reporte: " + e.getMessage());
        }
    }

    private static void modificarConfiguracion(Configuracion configuracion, Scanner scanner) {
        System.out.println("\n=== MODIFICAR CONFIGURACION ===");
        System.out.println("Presione Enter para conservar el valor actual.");

        System.out.print("Archivo [" + configuracion.getArchivo() + "]: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String nuevoArchivo = scanner.nextLine().trim();
        if (!nuevoArchivo.isEmpty()) {
            configuracion.setArchivo(nuevoArchivo);
        }

        System.out.print("Separador [" + configuracion.getSeparador() + "]: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String nuevoSeparador = scanner.nextLine();
        if (!nuevoSeparador.isEmpty()) {
            configuracion.setSeparador(nuevoSeparador);
        }

        System.out.print("Directorio de salida [" + configuracion.getDirectorioSalida() + "]: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String nuevaSalida = scanner.nextLine().trim();
        if (!nuevaSalida.isEmpty()) {
            configuracion.setDirectorioSalida(nuevaSalida);
        }

        System.out.print("Mostrar detalles (true/false) [" + configuracion.isMostrarDetalles() + "]: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String nuevoDetalles = scanner.nextLine().trim();
        if (!nuevoDetalles.isEmpty()) {
            if (nuevoDetalles.equalsIgnoreCase("true") || nuevoDetalles.equalsIgnoreCase("false")) {
                configuracion.setMostrarDetalles(Boolean.parseBoolean(nuevoDetalles));
            } else {
                System.out.println("Valor booleano no reconocido; se conserva el valor actual.");
            }
        }

        System.out.print("Max registros (entero positivo) [" + configuracion.getMaxRegistros() + "]: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String nuevoMax = scanner.nextLine().trim();
        if (!nuevoMax.isEmpty()) {
            try {
                int valorMax = Integer.parseInt(nuevoMax);
                if (valorMax > 0) {
                    configuracion.setMaxRegistros(valorMax);
                } else {
                    System.out.println("Debe ser un numero mayor a 0; se conserva el valor actual.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada no numerica ('" + nuevoMax + "'). NumberFormatException manejada; se conserva el valor actual.");
            }
        }

        System.out.print("Desea guardar estos cambios en " + configuracion.getRutaPropiedades() + "? (s/n): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String guardar = scanner.nextLine().trim().toLowerCase();
        if (guardar.equals("s") || guardar.equals("si")) {
            if (configuracion.guardarPropiedades()) {
                System.out.println("Propiedades guardadas en " + configuracion.getRutaPropiedades());
            }
        } else {
            System.out.println("Cambios aplicados unicamente para la sesion actual.");
        }
    }

    private static void ejecutarSimuladorPrecedencia(Scanner scanner) {
        System.out.println("\n=== SIMULADOR DE PRECEDENCIA DE CONFIGURACION ===");
        System.out.println("Ingrese valores opcionales para cada nivel (Enter para omitir):");

        System.out.print("1. Valor predeterminado en codigo [ej. ,]: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String defecto = scanner.nextLine();
        if (defecto.isEmpty()) {
            defecto = ",";
        }

        System.out.print("2. Valor en application.properties [ej. ;]: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String prop = scanner.nextLine();

        System.out.print("3. Valor en variable de ambiente CSV_SEPARATOR [ej. |]: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String env = scanner.nextLine();

        System.out.print("4. Valor en argumento de linea de comandos [ej. :]: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String arg = scanner.nextLine();

        String[] resultado = Configuracion.simularPrecedencia(defecto, prop, env, arg);

        System.out.println("\n--- Resultado de la precedencia ---");
        System.out.println("  Predeterminado       : " + defecto);
        System.out.println("  application.properties: " + (prop.isEmpty() ? "(no definido)" : prop));
        System.out.println("  Variable de ambiente : " + (env.isEmpty() ? "(no definida)" : env));
        System.out.println("  Argumento CLI        : " + (arg.isEmpty() ? "(no proporcionado)" : arg));
        System.out.println("  -----------------------------------------");
        System.out.println("  Valor ganador        : " + resultado[0]);
        System.out.println("  Fuente aplicada      : " + resultado[1]);
    }

    private static void crearArchivoCSV(Configuracion configuracion, Scanner scanner) {
        System.out.println("\n=== CREAR O AGREGAR DATOS A UN ARCHIVO CSV ===");
        System.out.print("Ruta del archivo CSV [ej. datos/prueba.csv]: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String ruta = scanner.nextLine().trim();
        if (ruta.isEmpty()) {
            System.out.println("Operacion cancelada.");
            return;
        }

        File archivo = new File(ruta);
        boolean existe = archivo.exists();
        boolean agregar = false;

        if (existe) {
            System.out.print("El archivo ya existe. Desea agregar filas al final (a) o sobrescribir (s)? [a/s]: ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String modo = scanner.nextLine().trim().toLowerCase();
            agregar = !modo.equals("s");
        }

        File carpetaPadre = archivo.getParentFile();
        if (carpetaPadre != null && !carpetaPadre.exists()) {
            carpetaPadre.mkdirs();
        }

        List<String> lineas = new ArrayList<>();
        if (!agregar) {
            System.out.print("Ingrese el encabezado (o Enter para omitir) [ej. valor o producto;precio]: ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String encabezado = scanner.nextLine().trim();
            if (!encabezado.isEmpty()) {
                lineas.add(encabezado);
            }
        }

        System.out.println("Ingrese cada fila de datos y presione Enter (linea vacia para terminar):");
        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String fila = scanner.nextLine().trim();
            if (fila.isEmpty()) {
                break;
            }
            lineas.add(fila);
        }

        if (lineas.isEmpty()) {
            System.out.println("No se ingresaron datos.");
            return;
        }

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivo, agregar))) {
            for (String linea : lineas) {
                escritor.write(linea);
                escritor.newLine();
            }
            System.out.println("Archivo guardado correctamente: " + archivo.getPath());
        } catch (IOException e) {
            System.out.println("Error al escribir el archivo: " + e.getMessage());
            return;
        }

        System.out.print("Desea establecer este archivo como el archivo activo? (s/n): ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String usar = scanner.nextLine().trim().toLowerCase();
        if (usar.equals("s") || usar.equals("si")) {
            configuracion.setArchivo(ruta);
            System.out.println("Archivo activo actualizado a: " + ruta);
        }
    }
}

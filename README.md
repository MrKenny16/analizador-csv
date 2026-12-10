# AnalizadorCSV - Ambiente de Ejecucion en Java

Aplicacion interactiva en Java que implementa y demuestra la configuracion externa mediante:

1. Argumentos de linea de comandos (`String[] args`)
2. Variables de ambiente (`System.getenv()`)
3. Archivo de propiedades (`config/application.properties` con `java.util.Properties`)
4. Valores predeterminados con politica de precedencia

## Estructura del proyecto

```text
analizador-csv/
├── src/
│   ├── AnalizadorCSV.java
│   └── Configuracion.java
├── config/
│   └── application.properties
└── datos/
    └── datos.csv
```

## Politica de precedencia

De mayor a menor prioridad:

1. Argumentos de linea de comandos (`args[0]` archivo, `args[1]` separador, `args[2]` directorioSalida)
2. Variables de ambiente (`CSV_SEPARATOR`, `ANALIZADOR_OUTPUT`)
3. Archivo `config/application.properties`
4. Valores predeterminados (`datos/datos.csv`, `,`, `salida`, `mostrarDetalles=false`, `maxRegistros=100`)

## Compilacion

Desde la carpeta `analizador-csv`:

```powershell
javac src\*.java
```

## Ejecucion

Sin argumentos (utiliza `config/application.properties`, variables de ambiente o valores por defecto):

```powershell
java -cp src AnalizadorCSV
```

Con argumentos de linea de comandos:

```powershell
java -cp src AnalizadorCSV datos/datos.csv ";" resultados
```

Con variables de ambiente en PowerShell:

```powershell
$env:CSV_SEPARATOR="|"
$env:ANALIZADOR_OUTPUT="reportes_env"
java -cp src AnalizadorCSV
```

## Funcionalidades interactivas

Al iniciar, el programa muestra la configuracion activa y despliega un menu interactivo para:

- Inspeccionar la configuracion actual y el origen de precedencia de cada parametro.
- Visualizar los argumentos recibidos en `String[] args`.
- Consultar variables de ambiente (`JAVA_HOME`, `ANALIZADOR_OUTPUT`, `CSV_SEPARATOR`, `DB_USER`, `DB_PASSWORD` oculta, u otra variable personalizada).
- Procesar archivos CSV numericos (estadisticas de suma, promedio, minimo, maximo, detalle por registro y exportacion de reporte al directorio de salida).
- Modificar la configuracion en memoria o guardarla en `config/application.properties`.
- Simular la precedencia entre fuentes de configuracion.
- Crear o agregar registros a archivos CSV de prueba.
- Recargar la configuracion desde las fuentes originales.

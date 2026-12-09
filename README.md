# Kata 6 - Persistencia con SQLite

## Objetivo

En esta kata he hecho una aplicación que lee personas desde una base de datos SQLite y muestra un resumen: la lista de personas, la persona mayor, la más joven y las personas nacidas a partir de un año.

La idea principal es que la base de datos quede escondida detrás de una interfaz. El resto del programa trabaja con objetos `Person` y con la interfaz `PersonRepository`, y no sabe nada de conexiones, consultas SQL ni `ResultSet`. Para demostrarlo, hay dos adaptadores que cumplen la misma interfaz: uno lee de SQLite y otro de un fichero de texto. Se puede cambiar de uno a otro sin tocar el resto del código.

## Cómo compilar y ejecutar

1. Abrir el proyecto en IntelliJ IDEA (detecta el `pom.xml` y descarga las dependencias).
2. Compilar con `mvn compile`, o en IntelliJ con *Build > Build Project*.
3. Ejecutar la clase `software.ulpgc.katas.Main` desde la raíz del proyecto (en IntelliJ, con el botón ▶).

El programa acepta dos argumentos opcionales:

| Argumento | Qué es | Por defecto |
|---|---|---|
| 1º | De dónde se leen los datos: `sqlite` o `file` | `sqlite` |
| 2º | Año para la búsqueda de personas nacidas desde ese año | `1998` |

Ejemplos: sin argumentos (SQLite y año 1998), `file` (lee del fichero) o `sqlite 2010`.

En IntelliJ los argumentos se ponen en *Edit Configurations > Program arguments*.

Para ejecutar los tests: `mvn test`, o clic derecho en `src/test/java` > *Run 'All Tests'*.

## Dependencias y versión de JDK

- JDK 27.
- Maven (yo he usado el que trae IntelliJ).
- Driver de SQLite: `org.xerial:sqlite-jdbc` versión 3.54.1.0. Es el que permite a Java conectarse a la base de datos con JDBC. Está en el `pom.xml`, así que Maven lo descarga solo.
- JUnit 5.13.4 y maven-surefire-plugin 3.5.3, solo para los tests.

Al usar SQLite, Java muestra unos avisos (`WARNING: A restricted method...`) porque el driver carga una librería nativa. No afectan al funcionamiento. Si se quieren quitar, hay que añadir la opción de VM `--enable-native-access=ALL-UNNAMED` (en los tests ya está puesta en el `pom.xml`).

## Estructura y clases principales

```
kata6/
├── data/
│   ├── people.sql     script para crear la tabla e insertar las personas
│   ├── people.db      la base de datos SQLite ya creada con ese script
│   └── people.tsv     los mismos datos en un fichero de texto (para el otro adaptador)
└── src/
    ├── main/java/software/ulpgc/katas/
    │   ├── Main.java
    │   ├── architecture/
    │   │   ├── Person.java
    │   │   ├── PersonRepository.java
    │   │   ├── PersonRepositoryException.java
    │   │   └── PeopleService.java
    │   └── infrastructure/
    │       ├── SqlitePersonRepository.java
    │       └── FilePersonRepository.java
    └── test/java/...  tests de los adaptadores y del servicio
```

**La tabla** (`data/people.sql`) se llama `people` y tiene tres columnas: `id`, `name` y `birthday` (la fecha de nacimiento, guardada como texto `AAAA-MM-DD`). Tiene 6 personas.

**Paquete `architecture`** (no depende de la base de datos):
- `Person`: el modelo. Un record con id, nombre y fecha de nacimiento.
- `PersonRepository`: el **puerto de salida**. Es la interfaz con lo que necesita la aplicación: `loadAll()` para cargar todas las personas y `loadBornSince(year)` para las nacidas desde un año.
- `PersonRepositoryException`: el error que lanzan los adaptadores cuando algo falla, siempre con un mensaje que explica qué ha pasado.
- `PeopleService`: el caso de uso. Recibe un `PersonRepository` (la interfaz, no la clase de SQLite) y calcula el resumen.

**Paquete `infrastructure`** (los adaptadores):
- `SqlitePersonRepository`: el **adaptador de SQLite**. Se conecta a la base, ejecuta las consultas y convierte cada fila del `ResultSet` en un `Person`. Solo hace eso.
- `FilePersonRepository`: el otro adaptador. Lee los mismos datos de `data/people.tsv`.

**`Main`**: elige el adaptador según el argumento, se lo pasa al servicio y muestra el resultado.

### Cómo funciona el adaptador de SQLite

1. **Conexión:** primero comprueba que el fichero `data/people.db` existe. Si no existe, lanza un error. Esto es importante porque, si no, el driver de SQLite crearía una base de datos vacía sin avisar y el programa parecería funcionar, pero sin datos. Después abre la conexión con `DriverManager.getConnection("jdbc:sqlite:data/people.db")`.
2. **Consulta:** usa `PreparedStatement`. En la consulta por año (`WHERE birthday >= ?`) el año se pasa con `setString`, no se pega dentro del texto del SQL.
3. **Mapeo:** recorre el `ResultSet` fila a fila con `next()` y en cada fila crea un `Person` leyendo las columnas `id`, `name` y `birthday`. El `ResultSet` nunca sale de esta clase.
4. **Cierre de recursos:** la conexión, la consulta y el `ResultSet` se abren con *try-with-resources*, así que se cierran solos aunque haya un error.
5. **Errores:** si salta una `SQLException`, se captura y se lanza una `PersonRepositoryException` con un mensaje claro. El `Main` la recoge y muestra `Error: ...`.

### Qué habría que cambiar para usar otro almacenamiento

Solo habría que crear otra clase que implemente `PersonRepository` (por ejemplo, para MySQL) y añadir una opción en el método `repositoryFor` del `Main`. El modelo, el servicio y el resto del programa no cambian. Es lo mismo que pasa ya con el adaptador de fichero.

## Vídeo

Enlace al vídeo: https://youtu.be/NVkPY0L1kmY

## Cómo he repetido la kata

He hecho la kata tres veces desde cero, cada una en su rama creada desde `master`, siguiendo los mismos pasos: datos (script, base y fichero), modelo y puerto, adaptador SQLite, adaptador de fichero, servicio y `Main`. En las tres he mantenido la misma estructura: conexión, consulta, mapeo del `ResultSet`, puerto de salida y uso desde `main`. En las tres he comprobado la consulta con SQLite, que el fichero da el mismo resultado y el error cuando falta la base.

- `first-try`: la primera versión. Además del resumen, busca una persona por su id.
- `second-try`: igual, pero cambiando datos de la tabla (dos personas distintas, por lo que la persona mayor pasa a ser otra).
- `third-try`: igual, pero cambiando la consulta: en lugar de buscar por id, busca las personas nacidas desde un año, con una consulta parametrizada.
- `develop`: parte de `third-try` y añade los tests y este README. Después se une a `master`, que tiene la versión final.

Partí del código que hizo el profesor en clase. Mantuve el modelo, el puerto y la estructura de paquetes, pero cambié algunas cosas para cumplir el enunciado: dejé solo la lectura (el objetivo es leer), cambié el segundo adaptador de MySQL a uno de fichero (así no hace falta Docker ni guardar contraseñas en el código), usé consultas con parámetros en vez de concatenar el id en el SQL, añadí un caso de uso y gestioné los errores con mensajes claros.

## Verificación

### Consulta con SQLite (`Main` sin argumentos)

```
Origen de datos: sqlite

Personas (6):
  1  Ana García         1998-03-14
  2  Luis Pérez         2001-07-02
  3  Marta Suárez       1995-11-23
  4  Carlos Medina      2003-01-30
  5  Lucía Hernández    1999-09-08
  6  Pablo Rodríguez    1997-05-17

Mayor:     Marta Suárez (1995-11-23)
Más joven: Carlos Medina (2003-01-30)

Nacidas desde 1998 (4):
  1  Ana García         1998-03-14
  5  Lucía Hernández    1999-09-08
  2  Luis Pérez         2001-07-02
  4  Carlos Medina      2003-01-30
```

### Mismo resultado con el adaptador de fichero (`file`)

Sale exactamente lo mismo que con SQLite, solo cambia la primera línea (`Origen de datos: file`).

### Año sin personas (`sqlite 2010`)

```
Nacidas desde 2010 (0):
  ninguna
```

### Fallo controlado: base de datos renombrada

Renombré temporalmente `data/people.db` y ejecuté el programa:
```
Origen de datos: sqlite
Error: No se encuentra la base de datos data\people.db
```
El programa avisa del problema y termina sin errores raros. Después volví a poner el nombre original.

### Tests automáticos

Con `mvn test` pasan los 8 tests:

```
Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 -- in software.ulpgc.katas.architecture.PeopleServiceTest
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in software.ulpgc.katas.infrastructure.RepositoriesTest
```

- `RepositoriesTest`: SQLite lee las 6 personas de la base incluida, la búsqueda por año devuelve las 4 personas correctas y en orden, un año sin personas devuelve una lista vacía, SQLite y el fichero devuelven lo mismo, y si falta la base (o el fichero) se lanza el error sin crear una base vacía.
- `PeopleServiceTest`: el servicio calcula bien la persona mayor y la más joven usando un repositorio falso en memoria (sin base de datos), y si no hay personas no da error.

### Resumen de las tres repeticiones

| Rama | Consulta SQLite | Fichero = SQLite | Caso de borde | Base renombrada |
|---|---|---|---|---|
| `first-try` | ✔ | ✔ | id 99 → "no existe" | ✔ error controlado |
| `second-try` | ✔ (mayor: Elena Castro) | ✔ | id 99 → "no existe" | ✔ error controlado |
| `third-try` | ✔ (4 nacidas desde 1998) | ✔ | 2010 → "ninguna" | ✔ error controlado |

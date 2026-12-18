# Planificador de alérgenos

Aplicación de escritorio para planificar el turno de producción de una fábrica de galletas con una sola línea de producción. El Planificador arma la cola del día con los pedidos pendientes y la aplicación calcula la limpieza entre pedidos según sus alérgenos, a qué hora termina la línea, si los pedidos urgentes alcanzan su despacho y si el turno se excede.

Proyecto del examen final transversal de Programación Orientada a Objetos (DSY1102), Duoc UC.

- Enunciado del caso: [docs/enunciado.md](docs/enunciado.md)
- Prototipo de las pantallas, como referencia visual: [docs/prototipo-pantallas/](docs/prototipo-pantallas/)

## Integrantes

- Esteban Perafan
- Milenko Barrales

## Stack

- Java 21
- JavaFX 21, con las vistas en FXML y estilos en CSS
- Maven
- Oracle Database, con el driver ojdbc17

## Cómo correrlo

Requiere JDK 21, Maven y una base de datos Oracle.

1. **Crear el usuario de la base.** Conectado a Oracle como administrador, en la base donde se trabajará (por ejemplo `FREEPDB1` o `XEPDB1`):

   ```sql
   CREATE USER planner IDENTIFIED BY "123456789" QUOTA UNLIMITED ON USERS;
   GRANT CREATE SESSION, CREATE TABLE TO planner;
   ```

2. **Revisar los datos de conexión** en `src/main/java/cl/duoc/planner/connection/DatabaseConnection.java`: `URL`, `USER` y `PASSWORD`. Por defecto apuntan a `localhost:1521/FREEPDB1` con el usuario anterior. Si la base es otra, se cambian ahí; ninguna otra clase tiene estos datos.

3. **Correr la aplicación** desde la raíz del repositorio:

   ```
   mvn javafx:run
   ```

   También se puede abrir como proyecto Maven en el IDE y correr la clase `cl.duoc.planner.Launcher`.

Al arrancar, la aplicación prepara la base sola: si las tablas no existen, las crea y carga los datos de ejemplo con el script `src/main/resources/database/planner.sql`. Si ya existen, no toca nada. Para partir de cero, basta con borrar las tablas y volver a abrir la aplicación.

El modelo de datos está en `docs/modelo-datos/`: el MER, el modelo relacional y el proyecto de Data Modeler.

## Convenciones

- El código va en inglés: paquetes, clases, métodos, variables y comentarios.
- Los commits van en español, en imperativo y con Conventional Commits: `feat: agrega el formulario de producto`, `fix: corrige la hora de término`.
- Nadie trabaja directo en `main`. Cada cambio va en su propia rama con el formato `tipo/descripcion` (`feat`, `fix`, `docs`, `refactor`, `chore`), por ejemplo `feat/product-form`.
- Todo entra a `main` por pull request. La idea es que lo revise el otro integrante antes de integrarlo.

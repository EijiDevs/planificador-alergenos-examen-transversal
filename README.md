# Planificador de alérgenos

Aplicación de escritorio para planificar el turno de una fábrica de galletas. Ordena los pedidos del día y calcula la limpieza entre ellos según sus alérgenos, la hora de término y si el turno se excede.

Examen final de Programación Orientada a Objetos (DSY1102), Duoc UC. Integrantes: Esteban Perafan y Milenko Barrales.

El caso está en [docs/enunciado.md](docs/enunciado.md).

## Modelo de datos

![Modelo relacional](docs/modelo-datos/planner-mr.png)

El MER y el proyecto de Data Modeler están en [docs/modelo-datos/](docs/modelo-datos/).

## Cómo correrlo

Requiere JDK 21, Maven y una base de datos Oracle.

1. **Crear el usuario de la base.** Conectado a Oracle como administrador, en la base donde se va a trabajar (por ejemplo `FREEPDB1` o `XEPDB1`):

   ```sql
   CREATE USER planner IDENTIFIED BY "123456789" QUOTA UNLIMITED ON USERS;
   GRANT CREATE SESSION, CREATE TABLE TO planner;
   ```

2. **Revisar los datos de conexión** en `src/main/java/cl/duoc/planner/connection/DatabaseConnection.java`. Por defecto apuntan a `localhost:1521/FREEPDB1` con el usuario anterior. Si la base es otra, se cambian ahí.

3. **Arrancar la aplicación** desde la raíz del repositorio:

   ```
   mvn javafx:run
   ```

   O abrir el proyecto en el IDE como proyecto Maven y correr la clase `cl.duoc.planner.Launcher`.

La primera vez, la app crea las tablas y carga datos de prueba del caso. Al planificar el día siguiente con los pedidos P-101 a P-104 salen las cifras del ejemplo 4.1.

## Convenciones

- El código va en inglés: paquetes, clases, métodos, variables y comentarios.
- Los commits van en español, en imperativo y con Conventional Commits: `feat: agrega el formulario de producto`, `fix: corrige la hora de término`.
- Nadie trabaja directo en `main`. Cada cambio va en su propia rama con el formato `tipo/descripcion` (`feat`, `fix`, `docs`, `refactor`, `chore`), por ejemplo `feat/product-form`.
- Todo entra a `main` por pull request. La idea es que lo revise el otro integrante antes de integrarlo.

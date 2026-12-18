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

Al arrancar, la aplicación prepara la base sola: si las tablas no existen, corre `src/main/resources/database/schema.sql` (las tablas y el catálogo de alérgenos) y después `seed.sql` (los datos de prueba del caso). Si ya existen, no toca nada. Para partir de cero, basta con borrar las tablas y volver a abrir la aplicación.

### Datos de prueba

Las fechas se calculan desde el día en que se crea la base:

- **Catálogo:** los productos del caso (las galletas de agua sin alérgenos, con leche, con leche y maní), más Leche y Chocolate, Avena y Huevo, y Soya desactivada.
- **Hoy:** un plan ya confirmado que termina con Galleta de Agua Clásica (pedidos P-090 y P-091, planificados).
- **Mañana:** los cuatro pedidos del ejemplo 4.1 del caso (P-101 a P-104, con P-103 urgente a las 11:00). Como la línea parte con la Galleta de Agua Clásica del plan de hoy, se reproducen las cifras del caso: 365 minutos ordenando a mano por escalera y 545, con 65 de horas extras, con P-103 primero.
- **Pasado mañana:** P-105 (Avena y Huevo) y P-106 (Leche y Chocolate, urgente a las 10:00).
- **Atrasado:** P-100, pendiente con entrega de ayer.

El modelo de datos está en `docs/modelo-datos/`: el MER, el modelo relacional y el proyecto de Data Modeler.

Si no hay conexión con la base, la aplicación lo avisa con un mensaje y sigue abierta.

## Qué hace cada pestaña

- **Mesa del turno**: el Planificador elige la fecha y con qué producto parte la línea (el último del plan del día anterior o, si no hay, el que él indique o línea limpia). Arma la cola con los pedidos pendientes, la ordena a mano o por escalera de alérgenos, y la aplicación recalcula en cada cambio la limpieza entre pedidos, la hora de término, si los urgentes alcanzan su despacho y si el turno se excede. Si el plan se excede o deja un urgente atrasado, pide confirmación antes de guardarlo. El plan más reciente, de hoy en adelante, se puede editar o eliminar.
- **Pedidos**: la bandeja de pedidos con filtro en vivo por texto, estado y fecha. Se crean, editan y eliminan en una ventana aparte; un pedido planificado no se modifica.
- **Catálogo**: los productos con sus alérgenos y filtro en vivo. Se crean y editan en una ventana aparte; en vez de eliminarse, se desactivan.

## Cómo está organizado el código

Patrón MVC, con servicios para las reglas del negocio y DAO para el acceso a datos. Paquete base `cl.duoc.planner`:

| Paquete | Qué tiene |
|---|---|
| (raíz) | `Launcher` (punto de entrada) y `App` (prepara la base y abre la ventana) |
| `model` | Las clases del negocio: `Product`, `Allergen`, `Order`, `ShiftPlan` (la cola y sus cálculos), `PlanItem` y la jerarquía `Cleaning` (`NoCleaning`, `QuickChange`, `DeepWash`) |
| `service` | Las reglas del negocio: `CatalogService`, `OrderService` y `ShiftPlanner`. Reciben sus DAO por la interfaz |
| `dao` | Las interfaces DAO (el contrato de acceso a datos) y `PersistenceException` |
| `dao.oracle` | Las clases que implementan cada DAO con JDBC contra Oracle |
| `connection` | `DatabaseConnection` (datos de conexión, abrir y cerrar) y `DatabaseInitializer` (crea las tablas si faltan) |
| `controller` | Un controlador por vista: la ventana principal, cada pestaña, los formularios y la confirmación de horas extras |

Las vistas FXML y la hoja de estilos están en `src/main/resources/cl/duoc/planner/view/`.

## Convenciones

- El código va en inglés: paquetes, clases, métodos, variables y comentarios.
- Los commits van en español, en imperativo y con Conventional Commits: `feat: agrega el formulario de producto`, `fix: corrige la hora de término`.
- Nadie trabaja directo en `main`. Cada cambio va en su propia rama con el formato `tipo/descripcion` (`feat`, `fix`, `docs`, `refactor`, `chore`), por ejemplo `feat/product-form`.
- Todo entra a `main` por pull request. La idea es que lo revise el otro integrante antes de integrarlo.

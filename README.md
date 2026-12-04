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

Requiere JDK 21 y Maven. Desde la raíz del repositorio:

```
mvn javafx:run
```

También se puede abrir como proyecto Maven en el IDE y correr la clase `cl.duoc.planner.Main`.

## Convenciones

- El código va en inglés: paquetes, clases, métodos, variables y comentarios.
- Los commits van en español, en imperativo y con Conventional Commits: `feat: agrega el formulario de producto`, `fix: corrige la hora de término`.
- Nadie trabaja directo en `main`. Cada cambio va en su propia rama con el formato `tipo/descripcion` (`feat`, `fix`, `docs`, `refactor`, `chore`), por ejemplo `feat/product-form`.
- Todo entra a `main` por pull request. La idea es que lo revise el otro integrante antes de integrarlo.

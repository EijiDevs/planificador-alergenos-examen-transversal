# Prototipo de pantallas (referencia)

Referencia visual para construir las vistas de la app. No es parte del código fuente: tiene datos fijos y no tiene lógica de negocio.

- `capturas/0-recorrido-tablero.png`: el recorrido completo del Planificador, del catálogo al plan confirmado.
- `capturas/`: cada pantalla a 1366 y 1920 px de ancho, los formularios con un error de ejemplo y el diálogo de horas extras.
- `codigo-prototipo/src/main/resources/proto/`: un FXML por vista y la hoja de estilos `estilos.css`, que cada FXML enlaza. Es la referencia real de las vistas: se abren en Scene Builder.
  - `principal.fxml`: la ventana con las pestañas.
  - `mesa.fxml`, `mesa-sin-plan-anterior.fxml` y `mesa-plan-confirmado.fxml`: los tres estados de la mesa del turno; la barra y la cola van en `cola-del-turno.fxml`.
  - `pedidos.fxml`, `catalogo.fxml`, `formulario-pedido.fxml`, `formulario-producto.fxml` y `horas-extras.fxml`.
- `codigo-prototipo/src/main/java/proto/`: controladores mínimos que solo ponen los datos de ejemplo, dan estilo a algunas celdas y abren las ventanas.

Para verlo corriendo: proyecto Maven con Java 21, `mvn javafx:run` dentro de `codigo-prototipo/`.

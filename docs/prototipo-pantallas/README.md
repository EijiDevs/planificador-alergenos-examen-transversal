# Prototipo de pantallas (referencia)

Referencia visual para construir las vistas de la app. No es parte del código fuente: tiene datos fijos y no tiene lógica.

- `capturas/0-recorrido-tablero.png`: el recorrido completo del Planificador, del catálogo al plan confirmado.
- `capturas/`: cada pantalla a 1366 y 1920 px de ancho, los formularios con un error de ejemplo y el diálogo de horas extras.
- `codigo-prototipo/`: el prototipo en JavaFX que generó las capturas, con la hoja de estilos (`estilos.css`). Las vistas de la app se arman en FXML con Scene Builder; esto solo sirve para ver cómo se ve y qué controles usa cada pantalla.

Para abrirlo: proyecto Maven con Java 21, `mvn javafx:run` dentro de `codigo-prototipo/`.

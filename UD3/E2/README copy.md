# E2 - Lista de reproducción

## Niveles realizados

- Nivel 1: mostramos el tiempo de reproducción y usamos una barra para avanzar o retroceder en el audio.
- Nivel 2: añadimos una lista de tres pistas con los botones Anterior y Siguiente. Al terminar una pista pasamos automáticamente a la siguiente y volvemos a la primera al terminar la lista.
- Reto: controlamos el error de una pista dañada, mostramos un aviso y pasamos a la siguiente. El disco gira mientras suena el audio y guardamos la pista y la posición al girar el móvil.

## ¿Qué pasa si onError devuelve false?

Si devuelve false, MediaPlayer entiende que no hemos gestionado el error y puede llamar también a onCompletion. En nuestro caso devolvemos true porque ya nos encargamos de mostrar el aviso y pasar a la siguiente pista, así evitamos que se cambie dos veces.

## Captura

![Lista de reproducción](../Captura/Capturaej2.png)

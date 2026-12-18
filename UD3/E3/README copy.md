# E3 - Reproductor de vídeo

## Niveles realizados

- Nivel 1: usamos PlayerView y ExoPlayer para reproducir automáticamente un vídeo local al abrir la aplicación.
- Nivel 2: añadimos un vídeo local y otro de Internet, los botones Anterior y Siguiente y un texto que muestra el estado del reproductor.
- Reto: ponemos subtítulos en el vídeo local, mostramos un mensaje si ocurre un error y permitimos reintentar la reproducción. Guardamos la posición al girar el móvil.

## Estados del reproductor

En Logcat usamos la etiqueta P3 para ver los estados del reproductor. La secuencia esperada al reproducir hasta el final de la lista es Cargando... → Listo → Terminado.

Secuencia observada en Logcat: pendiente de comprobar y anotar.

## Captura

![Reproductor de vídeo](../Captura/Capturaej3.png)

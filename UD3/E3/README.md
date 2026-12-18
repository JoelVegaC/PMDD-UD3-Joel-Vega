# E3 · Reproductor de vídeo

## Niveles implementados (pendientes de comprobar)
- Nivel 1: PlayerView con reproducción automática de video_prueba.mp4.
- Nivel 2: vídeo local y vídeo en red, botones Anterior/Siguiente y estados en español.
- Reto: subtítulos VTT en el vídeo local, aviso de error con Reintentar y posición guardada al girar.

## Secuencia de estados
La secuencia esperada es BUFFERING (Cargando…) → READY (Listo) → ENDED (Terminado). IDLE significa que el reproductor está sin preparar. Al cambiar de vídeo o si falta conexión puede volver a BUFFERING. Como hay dos vídeos, ENDED llega al terminar el último.

Pendiente: comprobar y anotar la secuencia real de Logcat con el filtro `tag:P3`.

## Prueba
Abrir la app y comprobar el vídeo local y sus subtítulos. Cambiar al vídeo de red; desconectar Internet y volver a cargarlo para comprobar Reintentar. Girar la pantalla a mitad de vídeo.

El enlace del vídeo remoto es el mismo de la demo; necesita Internet y depende del servidor externo.

## Captura
Pendiente: añadir una captura real de la app funcionando.

Referencia: https://developer.android.com/media/media3/exoplayer/media-items

## Abrir el proyecto
File → Open: seleccionar esta carpeta. Usar Gradle JDK 17 (también sirve 21) y Android SDK 35.

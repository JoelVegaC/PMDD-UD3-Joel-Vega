# E2 · Lista de reproducción

## Niveles implementados (pendientes de comprobar)
- Nivel 1: barra de progreso, salto de posición y tiempo en minutos y segundos.
- Nivel 2: tres pistas, anterior/siguiente circular y cambio automático al terminar.
- Reto: botón de prueba con pista_rota.mp3, aviso y salto a la siguiente, disco girando mientras suena y posición/pista conservadas al girar.

## ¿Qué pasa si onError devuelve false?
MediaPlayer considera el error sin gestionar y llama también al OnCompletionListener si está definido. En nuestro caso podría provocar un cambio de pista que no queremos repetir. Devolvemos true porque gestionamos el error y saltamos la pista rota nosotros.

## Prueba
Reproducir y mover la barra, pasar de la tercera pista a la primera, dejar terminar un audio, probar la pista dañada y girar el dispositivo mientras suena. La pista 1 es la del proyecto base; las pistas 2 y 3 son tonos de prueba generados para completar la lista.

## Captura
Pendiente: añadir una captura real de la app funcionando.

Referencia: https://developer.android.com/reference/android/media/MediaPlayer.OnErrorListener

## Abrir el proyecto
File → Open: seleccionar esta carpeta. Usar Gradle JDK 17 (también sirve 21) y Android SDK 35.

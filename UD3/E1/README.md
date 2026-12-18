# E1 · Botonera de sonidos

## Niveles implementados (pendientes de comprobar en el emulador)
- Nivel 1: tres botones de 80 dp y un SoundPool que permite solapar efectos.
- Nivel 2: música en bucle, Play/Pausa y volumen 0–100.
- Reto: velocidad de 0,5x a 2,0x, silencio y liberación de recursos en onStop.

## ¿Qué hace setMaxStreams()?
Indica cuántos sonidos del mismo SoundPool pueden reproducirse a la vez. Usamos 4 para que los efectos se puedan solapar. Si se alcanza el límite, SoundPool puede parar un sonido según su prioridad y antigüedad para reproducir otro.

## Prueba
Pulsar varios efectos seguidos, cambiar su velocidad, reproducir música, ajustar el volumen y activar Silencio. Salir de la app y volver para comprobar que se crean otra vez los recursos.

## Captura
Pendiente: añadir una captura real de la app funcionando.

Referencia: https://developer.android.com/reference/android/media/SoundPool

## Abrir el proyecto
File → Open: seleccionar esta carpeta. Usar Gradle JDK 17 (también sirve 21) y Android SDK 35.

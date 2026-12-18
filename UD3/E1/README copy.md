# E1 - Botonera de sonidos

## Niveles realizados

- Nivel 1: usamos tres botones grandes para reproducir distintos sonidos con SoundPool. Podemos reproducir varios efectos a la vez.
- Nivel 2: añadimos música de fondo en bucle con MediaPlayer, un botón de Play/Pausa y una barra de volumen del 0 al 100.
- Reto: podemos cambiar la velocidad de los efectos entre 0,5x y 2x y activar el silencio. Creamos los reproductores en onStart() y los liberamos en onStop().

## ¿Para qué sirve setMaxStreams()?

Sirve para indicar cuántos sonidos se pueden reproducir a la vez con SoundPool. En nuestro caso usamos setMaxStreams(4), por lo que podemos reproducir hasta cuatro efectos al mismo tiempo.

## Captura

![Botonera de sonidos](../Captura/Capturaej1.png)

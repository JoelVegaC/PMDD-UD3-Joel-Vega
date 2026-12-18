# E4 - Grabadora de notas de voz

## Niveles realizados

- Nivel 1: pedimos permiso para usar el micrófono al pulsar Grabar. Si se ha denegado antes, explicamos para qué lo necesitamos.
- Nivel 2: usamos MediaRecorder para grabar notas en formato M4A (MPEG-4 y AAC). Mostramos el nombre y el tamaño de la nota en KB y podemos escuchar la última grabación.
- Reto: añadimos un cronómetro y un medidor de sonido que se actualiza cada 100 ms. Descartamos las grabaciones de menos de un segundo y paramos la grabación si salimos de la pantalla.

## Ruta de la grabación

Guardamos las notas en la carpeta Music de nuestra aplicación. La ruta habitual es:

`/storage/emulated/0/Android/data/es.prometeo.pmdm.ud3.p4/files/Music/`

El nombre de cada nota incluye la fecha y la hora. Falta anotar el nombre exacto de la nota que aparece en Device Explorer.

## Captura

![Grabadora de notas de voz](../Captura/Capturaej4.png)

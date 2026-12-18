# E4 · Grabadora de notas de voz

## Niveles implementados (pendientes de comprobar)
- Nivel 1: permiso RECORD_AUDIO en el manifiesto, solicitud al pulsar Grabar y explicación si se denegó antes.
- Nivel 2: notas nota_AAAAMMDD_HHMMSS.m4a con MPEG-4 y AAC, nombre, tamaño en KB y reproducción de la última nota.
- Reto: cronómetro, nivel de sonido cada 100 ms, descarte de notas menores de un segundo y parada al salir de la app.

## Ruta de la nota
Usamos la carpeta Music propia de la aplicación. La ruta habitual en el emulador es `/storage/emulated/0/Android/data/es.prometeo.pmdm.ud3.p4/files/Music/nota_AAAAMMDD_HHMMSS.m4a`. Si no hay almacenamiento externo, usamos filesDir.

Pendiente: sustituir por la ruta real de la nota guardada y comprobada en Device Explorer (también se imprime en Logcat, tag P4).

## Prueba
Denegar el permiso y volver a pedirlo. Grabar varios segundos, parar y escuchar la nota. Probar una grabación menor de un segundo y salir al escritorio mientras se está grabando.

## Captura
Pendiente: añadir una captura real de la app funcionando.

Referencia: https://developer.android.com/media/platform/mediarecorder

## Abrir el proyecto
File → Open: seleccionar esta carpeta. Usar Gradle JDK 17 (también sirve 21) y Android SDK 35.

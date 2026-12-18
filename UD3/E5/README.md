# E5 · Editor de fotos

## Niveles implementados (pendientes de comprobar)
- Nivel 1: selector de fotos del sistema, carga con inSampleSize y lado mayor inferior a 1080 px, interruptor de escala de grises.
- Nivel 2: barras de brillo y contraste y rotación de 90 grados.
- Reto: comparación de JPEG, PNG y WebP a distintas calidades, con tiempo y tamaño, y guardado mediante MediaStore en Pictures/UD3.

## Comparación de formatos
Pulsamos «Comparar y guardar en galería» con la misma imagen. La app muestra los KB y los ms reales para rellenar esta tabla. PNG no pierde calidad y su parámetro de calidad no cambia la compresión. Los resultados dependen de la imagen y del dispositivo.

| Formato | Calidad | Tamaño (KB) | Tiempo (ms) |
|---|---:|---:|---:|
| JPEG | 50 | Pendiente | Pendiente |
| JPEG | 80 | Pendiente | Pendiente |
| JPEG | 100 | Pendiente | Pendiente |
| PNG | Sin pérdida | Pendiente | Pendiente |
| WebP | 50 | Pendiente | Pendiente |
| WebP | 80 | Pendiente | Pendiente |
| WebP | 100 | Pendiente | Pendiente |

Para una galería de fotos usaría JPEG o WebP porque normalmente ocupan menos que PNG. Para un icono con transparencia usaría PNG porque conserva el canal alfa y no pierde calidad. WebP también admite transparencia.

## Prueba
Elegir una foto grande y mirar `tag:P5` en Logcat para ver inSampleSize y dimensiones. Activar y desactivar gris, mover ambas barras, girar y exportar. Abrir la galería y comprobar los archivos en Pictures/UD3. En Android 9 o anterior se pide permiso para guardar.

## Captura
Pendiente: añadir una captura real de la app y completar la tabla con sus mediciones.

Referencia: https://developer.android.com/training/data-storage/shared/media

## Abrir el proyecto
File → Open: seleccionar esta carpeta. Usar Gradle JDK 17 (también sirve 21) y Android SDK 35.

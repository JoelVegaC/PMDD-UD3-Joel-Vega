package es.prometeo.pmdm.ud3.p5

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.SystemClock
import android.provider.MediaStore
import android.util.Log
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import es.prometeo.pmdm.ud3.p5.databinding.ActivityMainBinding
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import kotlin.math.max

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var original: Bitmap? = null
    private var actual: Bitmap? = null
    private var gris = false
    private var brillo = 0f
    private var contraste = 1f
    private var calidad = 80
    private var exportando = false

    // Usamos el selector del sistema sin pedir acceso a todas las fotos.
    private val elegirFoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) cargarDesdeUri(uri)
    }
    private val permisoGuardar = registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) exportar()
        else Toast.makeText(this, "Permiso denegado. No se puede guardar en la galería.", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnElegir.setOnClickListener {
            elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        binding.swGris.setOnCheckedChangeListener { _, marcado ->
            gris = marcado
            actualizarImagen()
        }
        binding.seekBrillo.setOnSeekBarChangeListener(escucharBarra { valor ->
            brillo = (valor - 100).toFloat()
            binding.txtBrillo.text = "Brillo: ${brillo.toInt()}"
            actualizarImagen()
        })
        binding.seekContraste.setOnSeekBarChangeListener(escucharBarra { valor ->
            contraste = valor / 10f
            binding.txtContraste.text = String.format(Locale.US, "Contraste: %.1fx", contraste)
            actualizarImagen()
        })
        binding.seekCalidad.setOnSeekBarChangeListener(escucharBarra { valor ->
            calidad = valor
            binding.txtCalidad.text = "Calidad de exportación: $valor%"
        })
        binding.btnRotar.setOnClickListener {
            val foto = actual
            if (foto != null) {
                val matriz = Matrix().apply { postRotate(90f) }
                actual = Bitmap.createBitmap(foto, 0, 0, foto.width, foto.height, matriz, true)
                actualizarImagen()
            }
        }
        binding.btnOriginal.setOnClickListener { restablecer() }
        binding.btnExportar.setOnClickListener { comprobarGuardado() }

        // También cargamos reducida la imagen de ejemplo que venía en la demo.
        val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(resources, R.drawable.paisaje, opciones)
        opciones.inSampleSize = muestreo(opciones.outWidth, opciones.outHeight)
        opciones.inJustDecodeBounds = false
        val foto = BitmapFactory.decodeResource(resources, R.drawable.paisaje, opciones)
        if (foto != null) mostrarNueva(foto, opciones.inSampleSize)
    }

    private fun escucharBarra(cambio: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) { cambio(progress) }
        override fun onStartTrackingTouch(sb: SeekBar) {}
        override fun onStopTrackingTouch(sb: SeekBar) {}
    }

    private fun cargarDesdeUri(uri: Uri) {
        try {
            // Primero leemos las dimensiones, sin cargar todos los píxeles.
            val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
            if (opciones.outWidth <= 0 || opciones.outHeight <= 0) error("Imagen no válida")
            opciones.inSampleSize = muestreo(opciones.outWidth, opciones.outHeight)
            opciones.inJustDecodeBounds = false
            val foto = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
                ?: error("No se pudo leer la foto")
            mostrarNueva(foto, opciones.inSampleSize)
        } catch (e: Exception) {
            Log.e("P5", "Error cargando foto", e)
            Toast.makeText(this, "No se pudo abrir la imagen", Toast.LENGTH_SHORT).show()
        }
    }

    private fun muestreo(ancho: Int, alto: Int): Int {
        // Dividimos por potencias de dos hasta que el lado mayor sea menor que 1080.
        var n = 1
        while (max(ancho, alto) / n >= 1080) n *= 2
        return n
    }

    private fun mostrarNueva(foto: Bitmap, sample: Int) {
        val lado = max(foto.width, foto.height)
        // Comprobamos también el tamaño final por si el decodificador redondea.
        val reducida = if (lado >= 1080) Bitmap.createScaledBitmap(foto,
            max(1, (foto.width * 1079f / lado).toInt()), max(1, (foto.height * 1079f / lado).toInt()), true) else foto
        original = reducida
        Log.d("P5", "inSampleSize=$sample · ${reducida.width}x${reducida.height}")
        restablecer()
    }

    private fun restablecer() {
        actual = original
        gris = false
        brillo = 0f
        contraste = 1f
        binding.swGris.isChecked = false
        binding.seekBrillo.progress = 100
        binding.seekContraste.progress = 10
        actualizarImagen()
    }

    private fun matrizColor(): ColorMatrix {
        // Combinamos gris, contraste y brillo sin ir perdiendo calidad con cada cambio.
        val matriz = ColorMatrix().apply { setSaturation(if (gris) 0f else 1f) }
        val desplazamiento = 128f * (1f - contraste) + brillo
        matriz.postConcat(ColorMatrix(floatArrayOf(
            contraste, 0f, 0f, 0f, desplazamiento,
            0f, contraste, 0f, 0f, desplazamiento,
            0f, 0f, contraste, 0f, desplazamiento,
            0f, 0f, 0f, 1f, 0f
        )))
        return matriz
    }

    private fun actualizarImagen() {
        val foto = actual ?: return
        binding.img.setImageBitmap(foto)
        binding.img.colorFilter = ColorMatrixColorFilter(matrizColor())
        binding.txtInfo.text = getString(R.string.info, foto.width, foto.height, foto.byteCount / 1024)
    }

    private fun comprobarGuardado() {
        if (exportando || actual == null) return
        if (Build.VERSION.SDK_INT < 29 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            permisoGuardar.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else exportar()
    }

    @Suppress("DEPRECATION")
    private fun exportar() {
        val foto = actual ?: return
        if (exportando) return
        exportando = true
        binding.btnExportar.isEnabled = false
        binding.txtExportacion.text = "Comparando formatos…"
        val filtro = matrizColor()
        val qElegida = calidad
        // Dibujamos una copia con el filtro aplicado para que se guarde lo que vemos.
        Thread {
            val informe = StringBuilder()
            var guardadas = 0
            try {
                val salida = Bitmap.createBitmap(foto.width, foto.height, Bitmap.Config.ARGB_8888)
                val pincel = Paint().apply { colorFilter = ColorMatrixColorFilter(filtro) }
                Canvas(salida).drawBitmap(foto, 0f, 0f, pincel)
                val webp = if (Build.VERSION.SDK_INT >= 30) Bitmap.CompressFormat.WEBP_LOSSY else Bitmap.CompressFormat.WEBP
                val formatos = arrayOf(Bitmap.CompressFormat.JPEG, Bitmap.CompressFormat.PNG, webp)
                val extensiones = arrayOf("jpg", "png", "webp")
                val tipos = arrayOf("image/jpeg", "image/png", "image/webp")
                val nombre = "UD3_${System.currentTimeMillis()}"
                for (i in formatos.indices) {
                    // Probamos varias calidades y medimos solo la compresión, no el guardado.
                    val calidades = if (i == 1) intArrayOf(100) else intArrayOf(50, 80, 100)
                    for (q in calidades) {
                        val inicio = SystemClock.elapsedRealtimeNanos()
                        val bytes = comprimir(salida, formatos[i], q)
                        val ms = (SystemClock.elapsedRealtimeNanos() - inicio) / 1000000.0
                        val fila = String.format(Locale.US, "%s %s: %.1f KB · %.1f ms", extensiones[i].uppercase(),
                            if (i == 1) "sin pérdida" else "q$q", bytes.size / 1024.0, ms)
                        informe.append(fila).append('\n')
                        Log.d("P5", fila)
                    }
                    val bytes = comprimir(salida, formatos[i], if (i == 1) 100 else qElegida)
                    guardarGaleria(bytes, "$nombre.${extensiones[i]}", tipos[i])
                    guardadas++
                }
                salida.recycle()
            } catch (e: Exception) {
                Log.e("P5", "Error exportando", e)
                informe.append("No se pudieron guardar todos los formatos.\n")
            }
            informe.append("Guardadas: $guardadas/3 · Pictures/UD3 · Calidad $qElegida% (PNG sin pérdida)")
            val texto = informe.toString()
            runOnUiThread {
                exportando = false
                if (!isDestroyed && !isFinishing) {
                    binding.btnExportar.isEnabled = true
                    binding.txtExportacion.text = texto
                    AlertDialog.Builder(this).setTitle("Comparación de formatos")
                        .setMessage(texto).setPositiveButton("Aceptar", null).show()
                }
            }
        }.start()
    }

    private fun comprimir(foto: Bitmap, formato: Bitmap.CompressFormat, q: Int): ByteArray {
        val buffer = ByteArrayOutputStream()
        if (!foto.compress(formato, q, buffer)) error("No se pudo comprimir")
        return buffer.toByteArray()
    }

    @Suppress("DEPRECATION")
    private fun guardarGaleria(bytes: ByteArray, nombre: String, tipo: String) {
        val valores = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, nombre)
            put(MediaStore.Images.Media.MIME_TYPE, tipo)
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/UD3")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            } else {
                val carpeta = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "UD3")
                carpeta.mkdirs()
                put(MediaStore.Images.Media.DATA, File(carpeta, nombre).absolutePath)
            }
        }
        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valores)
            ?: error("No se pudo crear el archivo")
        try {
            contentResolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("No se pudo escribir")
            if (Build.VERSION.SDK_INT >= 29) {
                valores.clear()
                valores.put(MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(uri, valores, null, null)
            }
        } catch (e: Exception) {
            contentResolver.delete(uri, null, null)
            throw e
        }
    }
}

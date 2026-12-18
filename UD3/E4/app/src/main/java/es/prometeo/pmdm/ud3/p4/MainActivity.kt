package es.prometeo.pmdm.ud3.p4

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import es.prometeo.pmdm.ud3.p4.databinding.ActivityMainBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class  MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var grabadora: MediaRecorder? = null
    private var reproductor: MediaPlayer? = null
    private var archivoActual: File? = null
    private var ultimaNota: File? = null
    private var inicio = 0L
    private val handler = Handler(Looper.getMainLooper())

    // Pedimos el permiso solo cuando el usuario quiere grabar.
    private val pedirPermiso = registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) iniciarGrabacion()
        else binding.txtEstado.text = "Sin permiso de micrófono. No podemos grabar."
    }

    private val medidor = object : Runnable {
        override fun run() {
            val r = grabadora ?: return
            val segundos = (SystemClock.elapsedRealtime() - inicio) / 1000
            binding.txtTiempo.text = String.format(Locale.US, "%02d:%02d", segundos / 60, segundos % 60)
            val nivel = try { r.maxAmplitude } catch (_: Exception) { 0 }
            binding.barraNivel.progress = nivel
            handler.postDelayed(this, 100)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ultimaNota = carpetaNotas().listFiles()?.filter { it.extension == "m4a" }?.maxByOrNull { it.lastModified() }
        mostrarUltima()
        binding.btnGrabar.setOnClickListener { comprobarPermiso() }
        binding.btnParar.setOnClickListener { pararGrabacion() }
        binding.btnEscuchar.setOnClickListener { escucharNota() }
    }

    private fun carpetaNotas(): File = getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: filesDir

    private fun comprobarPermiso() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            iniciarGrabacion()
        } else if (shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)) {
            // Explicamos por qué necesitamos el permiso si lo denegó antes.
            AlertDialog.Builder(this).setTitle("Permiso de micrófono")
                .setMessage("Necesitamos el micrófono para grabar las notas de voz.")
                .setPositiveButton("Continuar") { _, _ -> pedirPermiso.launch(Manifest.permission.RECORD_AUDIO) }
                .setNegativeButton("Cancelar", null).show()
        } else {
            pedirPermiso.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    @Suppress("DEPRECATION")
    private fun iniciarGrabacion() {
        if (grabadora != null) return
        liberarReproductor()
        val fecha = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val archivo = File(carpetaNotas(), "nota_$fecha.m4a")
        val r = MediaRecorder()
        try {
            // Usamos MPEG-4 como contenedor y AAC para codificar el audio.
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setOutputFile(archivo.absolutePath)
            r.prepare()
            r.start()
            grabadora = r
            archivoActual = archivo
            inicio = SystemClock.elapsedRealtime()
            binding.txtEstado.text = "Grabando…"
            binding.btnGrabar.isEnabled = false
            binding.btnParar.isEnabled = true
            binding.btnEscuchar.isEnabled = false
            handler.post(medidor)
        } catch (e: Exception) {
            r.release()
            archivo.delete()
            binding.txtEstado.text = "No se pudo grabar"
            Log.e("P4", "Error al grabar", e)
        }
    }

    private fun pararGrabacion() {
        val r = grabadora ?: return
        handler.removeCallbacks(medidor)
        val duracion = SystemClock.elapsedRealtime() - inicio
        val archivo = archivoActual
        var correcta = true
        try {
            r.stop()
        } catch (e: RuntimeException) {
            correcta = false
            Log.e("P4", "Grabación no válida", e)
        } finally {
            r.release()
            grabadora = null
            archivoActual = null
        }
        // Descartamos las grabaciones de menos de un segundo o que han fallado.
        if (correcta && duracion >= 1000 && archivo != null && archivo.length() > 0) {
            ultimaNota = archivo
            binding.txtEstado.text = "Nota guardada"
            Log.d("P4", "Ruta: ${archivo.absolutePath}")
        } else {
            archivo?.delete()
            binding.txtEstado.text = "Grabación descartada (muy corta o no válida)"
        }
        binding.barraNivel.progress = 0
        binding.btnGrabar.isEnabled = true
        binding.btnParar.isEnabled = false
        mostrarUltima()
    }

    private fun mostrarUltima() {
        val nota = ultimaNota
        binding.txtNota.text = if (nota == null) "Todavía no hay notas"
            else "${nota.name} · ${nota.length() / 1024} KB"
        binding.btnEscuchar.isEnabled = nota != null && grabadora == null
    }

    private fun escucharNota() {
        val nota = ultimaNota ?: return
        if (reproductor != null) {
            liberarReproductor()
            binding.txtEstado.text = "Reproducción parada"
            return
        }
        try {
            val mp = MediaPlayer()
            reproductor = mp
            mp.setDataSource(nota.absolutePath)
            mp.prepare()
            mp.setOnCompletionListener {
                liberarReproductor()
                binding.txtEstado.text = "Reproducción terminada"
            }
            mp.start()
            binding.txtEstado.text = "Escuchando última nota"
            binding.btnEscuchar.text = "Parar reproducción"
        } catch (e: Exception) {
            liberarReproductor()
            Toast.makeText(this, "No se pudo escuchar la nota", Toast.LENGTH_SHORT).show()
        }
    }

    private fun liberarReproductor() {
        reproductor?.release()
        reproductor = null
        binding.btnEscuchar.text = "Escuchar última nota"
    }

    override fun onStop() {
        // No dejamos el micrófono grabando cuando la app pasa a segundo plano.
        pararGrabacion()
        liberarReproductor()
        handler.removeCallbacks(medidor)
        super.onStop()
    }
}

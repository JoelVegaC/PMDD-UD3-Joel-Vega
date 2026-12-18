package es.prometeo.pmdm.ud3.p2

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.animation.LinearInterpolator
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import es.prometeo.pmdm.ud3.p2.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var player: MediaPlayer? = null
    private lateinit var giro: ObjectAnimator
    private val handler = Handler(Looper.getMainLooper())
    private val pistas = intArrayOf(R.raw.pista1, R.raw.pista2, R.raw.pista3)
    private val titulos = arrayOf("Pista original", "Tono de prueba 2", "Tono de prueba 3")
    private var indice = 0
    private var posicion = 0
    private var listo = false
    private var quiereReproducir = false

    // Actualizamos la barra cada 200 ms mientras tenemos una pista preparada.
    private val actualizador = object : Runnable {
        override fun run() {
            val mp = player
            if (mp != null && listo) {
                binding.seek.progress = mp.currentPosition
                binding.txtTiempo.text = tiempo(mp.currentPosition, mp.duration)
            }
            handler.postDelayed(this, 200)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        indice = savedInstanceState?.getInt("indice") ?: 0
        posicion = savedInstanceState?.getInt("posicion") ?: 0
        quiereReproducir = savedInstanceState?.getBoolean("reproducir") ?: false

        giro = ObjectAnimator.ofFloat(binding.imgDisco, "rotation", 0f, 360f).apply {
            duration = 4000
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
        }
        binding.btnPlayPausa.setOnClickListener {
            if (listo) {
                if (player?.isPlaying == true) pausar() else reproducir()
            }
        }
        binding.btnAnterior.setOnClickListener { cambiarPista(-1) }
        binding.btnSiguiente.setOnClickListener { cambiarPista(1) }
        // Usamos la pista dañada del profesor para probar que saltamos al siguiente audio.
        binding.btnPistaRota.setOnClickListener {
            preparar(R.raw.pista_rota, 0, true, true)
        }
        binding.seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser && listo) {
                    player?.seekTo(progress)
                    binding.txtTiempo.text = tiempo(progress, player?.duration ?: 0)
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })
    }

    private fun cambiarPista(paso: Int) {
        // Sumamos el tamaño para que Anterior también funcione desde la primera pista.
        indice = (indice + paso + pistas.size) % pistas.size
        preparar(pistas[indice], 0, true)
    }

    private fun preparar(resId: Int, desde: Int, reproducir: Boolean, rota: Boolean = false) {
        liberar()
        posicion = desde
        quiereReproducir = reproducir
        binding.txtPista.text = if (rota) "Probando pista_rota.mp3" else "${indice + 1}/${pistas.size} · ${titulos[indice]}"
        binding.seek.progress = 0
        binding.txtTiempo.setText(R.string.tiempo_inicial)
        mostrarEstado("Preparando")

        val mp = MediaPlayer()
        player = mp
        mp.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
        mp.setOnPreparedListener {
            if (player === it) {
                listo = true
                binding.seek.isEnabled = true
                binding.btnPlayPausa.isEnabled = true
                binding.seek.max = it.duration
                val inicio = desde.coerceIn(0, it.duration)
                it.seekTo(inicio)
                binding.seek.progress = inicio
                binding.txtTiempo.text = tiempo(inicio, it.duration)
                mostrarEstado("Preparado")
                if (quiereReproducir) reproducir()
            }
        }
        mp.setOnCompletionListener {
            if (player === it) cambiarPista(1)
        }
        mp.setOnErrorListener { origen, what, extra ->
            if (player === origen) {
                Log.e("P2", "Error $what / $extra")
                errorPista(rota)
            }
            // Devolvemos true porque ya hemos gestionado el error.
            true
        }
        try {
            val uri = Uri.parse("android.resource://$packageName/$resId")
            mp.setDataSource(this, uri)
            mp.prepareAsync()
        } catch (e: Exception) {
            Log.e("P2", "No se pudo abrir la pista", e)
            errorPista(rota)
        }
    }

    private fun errorPista(rota: Boolean) {
        liberar()
        mostrarEstado("Error de reproducción")
        Toast.makeText(this, if (rota) "Pista dañada, pasamos a la siguiente" else "No se pudo reproducir", Toast.LENGTH_LONG).show()
        if (rota) cambiarPista(1)
        else quiereReproducir = false
    }

    private fun reproducir() {
        player?.start()
        quiereReproducir = true
        mostrarEstado("Reproduciendo")
        binding.btnPlayPausa.setText(R.string.pausa)
        if (giro.isPaused) giro.resume() else if (!giro.isStarted) giro.start()
    }

    private fun pausar() {
        player?.pause()
        quiereReproducir = false
        mostrarEstado("Pausado")
        binding.btnPlayPausa.setText(R.string.play)
        giro.pause()
    }

    private fun mostrarEstado(estado: String) {
        binding.txtEstado.text = getString(R.string.estado, estado)
        Log.d("P2", estado)
    }

    private fun liberar() {
        listo = false
        player?.release()
        player = null
        giro.cancel()
        binding.imgDisco.rotation = 0f
        binding.seek.isEnabled = false
        binding.btnPlayPausa.isEnabled = false
        binding.btnPlayPausa.setText(R.string.play)
    }

    private fun tiempo(actual: Int, total: Int): String {
        fun mmss(ms: Int) = String.format(Locale.US, "%d:%02d", ms / 60000, ms / 1000 % 60)
        return "${mmss(actual)} / ${mmss(total)}"
    }

    override fun onStart() {
        super.onStart()
        preparar(pistas[indice], posicion, quiereReproducir)
        handler.post(actualizador)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Guardamos la pista y el segundo para recuperarlos al girar el móvil.
        outState.putInt("indice", indice)
        outState.putInt("posicion", if (listo) player?.currentPosition ?: posicion else posicion)
        outState.putBoolean("reproducir", quiereReproducir)
    }

    override fun onStop() {
        handler.removeCallbacks(actualizador)
        if (listo) posicion = player?.currentPosition ?: posicion
        liberar()
        super.onStop()
    }
}

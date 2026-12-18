package es.prometeo.pmdm.ud3.p1

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Bundle
import android.util.Log
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import es.prometeo.pmdm.ud3.p1.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var soundPool: SoundPool? = null
    private var musica: MediaPlayer? = null
    private var idBeep = 0
    private var idBoing = 0
    private var idTambor = 0
    private var efectosListos = 0
    private var volumen = 1f
    private var velocidad = 1f
    private var silencio = false
    private val sonidosActivos = mutableListOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Usamos los tres botones para reproducir los efectos.
        binding.btnBeep.setOnClickListener { reproducirEfecto(idBeep) }
        binding.btnBoing.setOnClickListener { reproducirEfecto(idBoing) }
        binding.btnTambor.setOnClickListener { reproducirEfecto(idTambor) }
        binding.btnPlay.setOnClickListener {
            musica?.let {
                if (it.isPlaying) {
                    it.pause()
                    mostrarMusica("en pausa")
                } else {
                    it.start()
                    mostrarMusica("sonando")
                }
            }
        }
        binding.btnStop.setOnClickListener {
            musica?.let { it.pause(); it.seekTo(0) }
            mostrarMusica("parada")
        }

        // Convertimos el porcentaje de la barra a un volumen entre 0 y 1.
        binding.seekVolumen.setOnSeekBarChangeListener(escucharBarra { valor ->
            volumen = valor / 100f
            binding.txtVolumen.text = "Volumen: $valor%"
            actualizarVolumen()
        })
        binding.seekVelocidad.setOnSeekBarChangeListener(escucharBarra { valor ->
            velocidad = (5 + valor) / 10f
            binding.txtVelocidad.text = String.format(Locale.US, "Velocidad: %.1fx", velocidad)
        })
        binding.swSilencio.setOnCheckedChangeListener { _, marcado ->
            silencio = marcado
            actualizarVolumen()
        }
    }

    private fun escucharBarra(cambio: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(barra: SeekBar, progreso: Int, usuario: Boolean) {
            cambio(progreso)
        }
        override fun onStartTrackingTouch(barra: SeekBar) {}
        override fun onStopTrackingTouch(barra: SeekBar) {}
    }

    override fun onStart() {
        super.onStart()
        // Creamos un solo SoundPool y permitimos hasta cuatro efectos a la vez.
        efectosListos = 0
        binding.txtEfectos.setText(R.string.efectos_cargando)
        activarEfectos(false)
        val atributos = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        val pool = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(atributos).build()
        soundPool = pool
        pool.setOnLoadCompleteListener { origen, id, estado ->
            if (soundPool === origen && estado == 0) {
                efectosListos++
                binding.txtEfectos.text = getString(R.string.efectos_listos, efectosListos)
                activarEfectos(efectosListos == 3)
                Log.d("P1", "Efecto $id cargado")
            }
        }
        idBeep = pool.load(this, R.raw.efecto_beep, 1)
        idBoing = pool.load(this, R.raw.efecto_boing, 1)
        idTambor = pool.load(this, R.raw.efecto_tambor, 1)

        // Creamos la música de fondo en bucle y aplicamos el volumen actual.
        musica = MediaPlayer.create(this, R.raw.pista1)?.apply { isLooping = true }
        binding.btnPlay.isEnabled = musica != null
        binding.btnStop.isEnabled = musica != null
        actualizarVolumen()
        mostrarMusica("parada")
    }

    private fun activarEfectos(activos: Boolean) {
        binding.btnBeep.isEnabled = activos
        binding.btnBoing.isEnabled = activos
        binding.btnTambor.isEnabled = activos
    }

    private fun reproducirEfecto(id: Int) {
        if (silencio || efectosListos < 3) return
        val stream = soundPool?.play(id, volumen, volumen, 1, 0, velocidad) ?: 0
        if (stream != 0) {
            sonidosActivos.add(stream)
            if (sonidosActivos.size > 4) sonidosActivos.removeAt(0)
        }
    }

    private fun actualizarVolumen() {
        val v = if (silencio) 0f else volumen
        musica?.setVolume(v, v)
        for (stream in sonidosActivos) soundPool?.setVolume(stream, v, v)
    }

    private fun mostrarMusica(estado: String) {
        binding.txtMusica.text = getString(R.string.musica_estado, estado)
        binding.btnPlay.setText(if (estado == "sonando") R.string.pausa else R.string.play)
        Log.d("P1", "Música: $estado")
    }

    override fun onStop() {
        // Liberamos los dos reproductores cuando dejamos de ver la pantalla.
        soundPool?.release()
        soundPool = null
        musica?.release()
        musica = null
        sonidosActivos.clear()
        super.onStop()
    }
}

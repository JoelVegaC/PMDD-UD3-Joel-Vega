package es.prometeo.pmdm.ud3.p3

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import es.prometeo.pmdm.ud3.p3.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var player: ExoPlayer? = null
    private var indice = 0
    private var posicion = 0L
    private var reproducirAlVolver = true
    private var hayError = false
    private val urlRed = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4"

    private val escucha = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            // Mostramos los estados en español y también los apuntamos en Logcat.
            val estado = when (playbackState) {
                Player.STATE_IDLE -> "Sin preparar"
                Player.STATE_BUFFERING -> "Cargando…"
                Player.STATE_READY -> "Listo"
                Player.STATE_ENDED -> "Terminado"
                else -> "Desconocido"
            }
            Log.d("P3", "Estado: $estado")
            if (!hayError) binding.txtEstado.text = estado
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            binding.txtTitulo.text = mediaItem?.mediaMetadata?.title ?: ""
        }

        override fun onPlayerError(error: PlaybackException) {
            hayError = true
            binding.txtEstado.text = "No se pudo reproducir el vídeo. Comprueba la conexión o vuelve a intentarlo."
            binding.btnReintentar.visibility = View.VISIBLE
            Log.e("P3", "Error: ${error.errorCodeName}", error)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        indice = savedInstanceState?.getInt("indice") ?: 0
        posicion = savedInstanceState?.getLong("posicion") ?: 0L
        reproducirAlVolver = savedInstanceState?.getBoolean("reproducir") ?: true

        binding.btnAnterior.setOnClickListener { cambiar(-1) }
        binding.btnSiguiente.setOnClickListener { cambiar(1) }
        binding.btnReintentar.setOnClickListener {
            hayError = false
            binding.btnReintentar.visibility = View.GONE
            player?.prepare()
            player?.play()
        }
    }

    private fun cambiar(paso: Int) {
        val p = player ?: return
        val nuevo = (p.currentMediaItemIndex + paso + 2) % 2
        hayError = false
        binding.btnReintentar.visibility = View.GONE
        p.seekTo(nuevo, 0L)
        if (p.playbackState == Player.STATE_IDLE) p.prepare()
        p.play()
    }

    private fun iniciarReproductor() {
        // Añadimos subtítulos WebVTT al vídeo local del proyecto base.
        val subtitulos = MediaItem.SubtitleConfiguration.Builder(Uri.parse("asset:///subtitulos.vtt"))
            .setMimeType(MimeTypes.TEXT_VTT)
            .setLanguage("es")
            .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
            .build()
        val local = MediaItem.Builder()
            .setUri("android.resource://$packageName/${R.raw.video_prueba}")
            .setMediaMetadata(MediaMetadata.Builder().setTitle("Vídeo local").build())
            .setSubtitleConfigurations(listOf(subtitulos)).build()
        val red = MediaItem.Builder().setUri(urlRed)
            .setMediaMetadata(MediaMetadata.Builder().setTitle("Vídeo en red").build()).build()

        hayError = false
        binding.btnReintentar.visibility = View.GONE
        val p = ExoPlayer.Builder(this).build()
        player = p
        binding.playerView.player = p
        p.addListener(escucha)
        p.setMediaItems(listOf(local, red), indice, posicion)
        p.playWhenReady = reproducirAlVolver
        p.prepare()
    }

    private fun guardarPosicion() {
        player?.let {
            indice = it.currentMediaItemIndex
            posicion = it.currentPosition
            reproducirAlVolver = it.playWhenReady
        }
    }

    override fun onStart() {
        super.onStart()
        iniciarReproductor()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Conservamos el vídeo y su posición cuando se recrea la Activity.
        guardarPosicion()
        outState.putInt("indice", indice)
        outState.putLong("posicion", posicion)
        outState.putBoolean("reproducir", reproducirAlVolver)
    }

    override fun onStop() {
        guardarPosicion()
        binding.playerView.player = null
        player?.removeListener(escucha)
        player?.release()
        player = null
        super.onStop()
    }
}

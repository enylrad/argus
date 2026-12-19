package es.enylrad.argus.trial

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts

/** The same light in every measure: the screen is a good part of what the phone spends. */
private const val SCREEN_BRIGHTNESS = 0.5f

/**
 * The trial. The computer starts a block with
 * `am start -n es.enylrad.argus.trial/.MainActivity --es block Speed`, and stops it with `--es block Stop`.
 */
class MainActivity : ComponentActivity() {
    private val trial get() = application as TrialApplication
    private val askForCamera = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) trial.blocks.start(Request(Block.Look))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        volumeControlStream = AudioManager.STREAM_MUSIC
        window.attributes = window.attributes.apply { screenBrightness = SCREEN_BRIGHTNESS }
        setContent { TrialScreen(trial.watch, trial.blocks) }
        if (hasCamera()) obey(intent) else askForCamera.launch(Manifest.permission.CAMERA)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (hasCamera()) obey(intent)
    }

    override fun onStart() {
        super.onStart()
        if (hasCamera()) trial.blocks.onShown()
    }

    override fun onStop() {
        trial.blocks.onHidden()
        super.onStop()
    }

    private fun hasCamera() =
        checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    private fun obey(order: Intent) {
        val name = order.getStringExtra("block")
        val block = Block.entries.find { it.name == name }
        when {
            block != null -> trial.blocks.start(
                Request(
                    block = block,
                    processor = order.choice("processor", Processor.Cpu),
                    resolution = order.choice("resolution", Resolution.Low),
                    from = order.getIntExtra("from", 0),
                    help = order.choice("help", Help.None),
                    neighbor = order.getStringExtra("neighbor"),
                ),
            )

            name == null -> trial.blocks.start(Request(Block.Look))

            else -> trial.blocks.stop()
        }
    }
}

private inline fun <reified Choice : Enum<Choice>> Intent.choice(name: String, default: Choice): Choice =
    getStringExtra(name)?.let { enumValueOf<Choice>(it) } ?: default

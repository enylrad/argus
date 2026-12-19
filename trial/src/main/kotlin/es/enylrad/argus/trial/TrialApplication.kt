package es.enylrad.argus.trial

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Holds the camera outside the screen, because one block goes on without it. */
class TrialApplication : Application() {
    val watch by lazy { Watch(this, FaceCamera(this)) }
    val blocks by lazy {
        Blocks(
            context = this,
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
            watch = watch,
            sensors = PhoneSensors(this),
            voice = Voice(this),
        )
    }
}

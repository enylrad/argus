package es.enylrad.argus.core.session

import kotlinx.coroutines.flow.StateFlow

/** Whether the camera can be used, and how to ask for it. Each app gives its own. */
interface CameraAccess {
    val isAllowed: StateFlow<Boolean>

    /** Shows the question of Android or, when it no longer can, the settings of the app. */
    fun ask()
}

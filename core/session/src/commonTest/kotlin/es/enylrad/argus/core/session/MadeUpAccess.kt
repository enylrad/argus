package es.enylrad.argus.core.session

import kotlinx.coroutines.flow.MutableStateFlow

/** An access that is given and taken away by the test. */
internal class MadeUpAccess : CameraAccess {
    override val isAllowed = MutableStateFlow(true)
    var timesAsked = 0
        private set

    override fun ask() {
        timesAsked++
    }
}

package es.enylrad.argus.core.session

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

/**
 * Turns the [source] on and off, and hands out what is seen. There is only one, and nothing else opens the camera.
 *
 * It works in its [scope], which lasts as long as the app and is away from the thread of the screen.
 */
class WatchSession(
    private val source: ObservationSource,
    private val access: CameraAccess,
    scope: CoroutineScope = CoroutineScope(Dispatchers.Default),
) {
    private val watchers = MutableStateFlow(emptyList<Watcher>())
    private val attempts = MutableStateFlow(0)

    init {
        scope.launch {
            // The source is not turned on until it has closed for those who watched before.
            watchers.map { it.firstOrNull()?.updates }.distinctUntilChanged().collectLatest { updates ->
                if (updates != null) turnOn(updates)
            }
        }
    }

    /**
     * What is seen, from [SessionUpdate.Starting] on. The source is on while somebody collects this, and goes off as
     * soon as the last one leaves.
     *
     * All who watch at a time share the source, at the [rhythm] of whoever asks for more. One who arrives later gets
     * the last update, and one who is slow misses some and gets the newest.
     */
    fun watch(rhythm: StateFlow<Rhythm>): Flow<SessionUpdate> = flow {
        val everybody = watchers.updateAndGet { others ->
            others + Watcher(rhythm, others.firstOrNull()?.updates ?: newUpdates())
        }
        val watcher = everybody.last()
        try {
            // Whoever turns the source on is told so, however soon it sees something.
            if (everybody.size == 1) emit(SessionUpdate.Starting)
            emitAll(watcher.updates)
        } finally {
            watchers.update { it - watcher }
        }
    }.distinctUntilChanged()

    /** Shows what the source sees. */
    @Composable
    fun LiveImage(modifier: Modifier) = source.LiveImage(modifier)

    fun askForCamera() = access.ask()

    /** Turns the source off and on again, such as after a fault. */
    fun tryAgain() {
        // 1 fault nobody could notice: whether the attempts are counted up or down.
        attempts.update { it + 1 }
    }

    /** The source is on, and gives its [updates], until this is cancelled. */
    private suspend fun turnOn(updates: MutableStateFlow<SessionUpdate>) = coroutineScope {
        val rhythm = rhythmOfAll().stateIn(this)
        combine(access.isAllowed, attempts) { isAllowed, _ -> isAllowed }.collectLatest { isAllowed ->
            seenWhen(isAllowed, rhythm).collect(updates)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun rhythmOfAll(): Flow<Rhythm> = watchers.flatMapLatest { everybody ->
        combine(everybody.map { it.rhythm }) { if (Rhythm.EveryImage in it) Rhythm.EveryImage else Rhythm.Saving }
    }

    private fun seenWhen(isAllowed: Boolean, rhythm: StateFlow<Rhythm>): Flow<SessionUpdate> = flow {
        if (isAllowed) {
            emit(SessionUpdate.Starting)
            emitAll(source.sights(rhythm).map(::updateOf))
        } else {
            emit(SessionUpdate.Blocked(Blocker.NoPermission))
        }
    }
}

/** Somebody who watches. All who do it at a time have the same [updates]. */
private class Watcher(val rhythm: StateFlow<Rhythm>, val updates: MutableStateFlow<SessionUpdate>)

private fun newUpdates() = MutableStateFlow<SessionUpdate>(SessionUpdate.Starting)

private fun updateOf(sight: Sight): SessionUpdate = when (sight) {
    is Sight.Seen -> SessionUpdate.Watching(sight.observation)
    is Sight.Blocked -> SessionUpdate.Blocked(sight.why)
}

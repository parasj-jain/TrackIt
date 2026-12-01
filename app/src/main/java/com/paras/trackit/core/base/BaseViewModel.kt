package com.paras.trackit.core.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.time.DurationUnit
import kotlin.time.toDuration

abstract class BaseViewModel<State: UiState, Intent: UiIntent, Effect: UiEffect> : ViewModel() {

    // Initial state : must be provided by subclass
    abstract fun initialState(): State

    // State - represent current ui state
    private val _state = MutableStateFlow(initialState())
    val state : StateFlow<State> = _state.asStateFlow()

    // Intent - receive user action (Channel is better than SharedFlow for one time actions)
    private val _intent = Channel<Intent>(Channel.UNLIMITED)

    // Effect - one-time side effects (Navigation, Toasts, etc.)
    private val _effect = Channel<Effect>(Channel.UNLIMITED)
    val effect = _effect.receiveAsFlow()

    private var timeoutJob: Job? = null

    companion object {
        const val TIMEOUT_DELAY = 30000L // 30 Sec
    }

    init {
        subscribeToIntents()
    }

    private fun subscribeToIntents() {
        viewModelScope.launch(Dispatchers.IO) {
            _intent.receiveAsFlow().collect { intent ->
                Timber.d(
                    "[%s] Intent received: %s",
                    this@BaseViewModel::class.java.simpleName,
                    intent
                )
                handleIntent(intent)
            }
        }
    }

    fun sendIntent(intent: Intent) {
        _intent.trySend(intent)
    }

    protected abstract suspend fun handleIntent(intent: Intent)

    protected fun setState(reducer: State.() -> State) {
        _state.value = _state.value.reducer()
    }

    protected fun sendEffect(effect: Effect) {
        Timber.d("[%s] Effect sent: %s", this::class.java.simpleName, effect)
        _effect.trySend(effect)
    }

    protected fun currentState() : State = _state.value

    fun waitForTimeoutError(timeOutDelay: Long = TIMEOUT_DELAY, onTimedOut: () -> Unit) {
        cancelTimeout()
        timeoutJob = viewModelScope.launch(Dispatchers.IO) {
            delay(timeOutDelay.toDuration(DurationUnit.MILLISECONDS))
            onTimedOut.invoke()
        }
    }

    fun cancelTimeout() {
        timeoutJob?.let {
            if (it.isActive) {
                it.cancel()
            }
        }
        timeoutJob = null
    }

}

interface UiState

interface UiIntent

interface UiEffect
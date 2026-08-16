package com.example

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ViewModel managing the Stopwatch business logic and state.
 * Uses high-precision clock intervals to avoid drift during execution.
 */
class StopwatchViewModel : ViewModel() {

  private val _state = MutableStateFlow(StopwatchState())
  val state: StateFlow<StopwatchState> = _state.asStateFlow()

  private var timerJob: Job? = null
  private var startTimeRealtime: Long = 0L
  private var accumulatedTimeBeforeResume: Long = 0L

  /**
   * Starts the stopwatch from zero.
   */
  fun start() {
    if (_state.value.status != StopwatchStatus.IDLE) return
    accumulatedTimeBeforeResume = 0L
    startTimeRealtime = SystemClock.elapsedRealtime()
    _state.update { it.copy(status = StopwatchStatus.RUNNING, elapsedTimeMs = 0L) }
    startTicker()
  }

  /**
   * Pauses the currently running stopwatch, preserving the accumulated elapsed time.
   */
  fun pause() {
    if (_state.value.status != StopwatchStatus.RUNNING) return
    timerJob?.cancel()
    val now = SystemClock.elapsedRealtime()
    accumulatedTimeBeforeResume += (now - startTimeRealtime)
    _state.update {
      it.copy(
        status = StopwatchStatus.PAUSED,
        elapsedTimeMs = accumulatedTimeBeforeResume
      )
    }
  }

  /**
   * Resumes the paused stopwatch from the previous accumulated time.
   */
  fun resume() {
    if (_state.value.status != StopwatchStatus.PAUSED) return
    startTimeRealtime = SystemClock.elapsedRealtime()
    _state.update { it.copy(status = StopwatchStatus.RUNNING) }
    startTicker()
  }

  /**
   * Resets the stopwatch back to 00:00:00 and sets state to IDLE.
   */
  fun reset() {
    timerJob?.cancel()
    accumulatedTimeBeforeResume = 0L
    startTimeRealtime = 0L
    _state.update {
      StopwatchState(
        elapsedTimeMs = 0L,
        status = StopwatchStatus.IDLE
      )
    }
  }

  /**
   * Launches a lightweight coroutine ticker that updates the elapsed time at ~30ms intervals.
   */
  private fun startTicker() {
    timerJob?.cancel()
    timerJob = viewModelScope.launch {
      while (isActive) {
        val currentElapsed = accumulatedTimeBeforeResume + (SystemClock.elapsedRealtime() - startTimeRealtime)
        _state.update { it.copy(elapsedTimeMs = currentElapsed) }
        delay(30L)
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    timerJob?.cancel()
  }
}

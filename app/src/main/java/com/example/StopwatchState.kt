package com.example

/**
 * Represents the execution state of the stopwatch.
 */
enum class StopwatchStatus {
  IDLE,
  RUNNING,
  PAUSED
}

/**
 * Immutable UI state holding the elapsed time and button availability states.
 * Formats time strictly to HH:MM:SS as well as providing sub-second precision.
 */
data class StopwatchState(
  val elapsedTimeMs: Long = 0L,
  val status: StopwatchStatus = StopwatchStatus.IDLE
) {
  val hours: Long get() = (elapsedTimeMs / 3600000)
  val minutes: Long get() = (elapsedTimeMs % 3600000) / 60000
  val seconds: Long get() = (elapsedTimeMs % 60000) / 1000
  val centiseconds: Long get() = (elapsedTimeMs % 1000) / 10

  /**
   * Elapsed time in standard HH:MM:SS format
   */
  val formattedTime: String
    get() = String.format("%02d:%02d:%02d", hours, minutes, seconds)

  /**
   * Centiseconds for smooth visual feedback
   */
  val formattedCentiseconds: String
    get() = String.format(".%02d", centiseconds)

  val isStartEnabled: Boolean
    get() = status == StopwatchStatus.IDLE

  val isPauseEnabled: Boolean
    get() = status == StopwatchStatus.RUNNING

  val isResumeEnabled: Boolean
    get() = status == StopwatchStatus.PAUSED

  val isResetEnabled: Boolean
    get() = status != StopwatchStatus.IDLE || elapsedTimeMs > 0L
}

package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Stopwatch", appName)
  }

  @Test
  fun `test stopwatch state formatting`() {
    val state = StopwatchState(
      elapsedTimeMs = 3661050L, // 1 hour, 1 minute, 1 second, 50 ms
      status = StopwatchStatus.RUNNING
    )
    assertEquals("01:01:01", state.formattedTime)
    assertEquals(".05", state.formattedCentiseconds)
    assertFalse(state.isStartEnabled)
    assertTrue(state.isPauseEnabled)
    assertFalse(state.isResumeEnabled)
    assertTrue(state.isResetEnabled)
  }

  @Test
  fun `test stopwatch idle state`() {
    val state = StopwatchState()
    assertEquals("00:00:00", state.formattedTime)
    assertEquals(".00", state.formattedCentiseconds)
    assertTrue(state.isStartEnabled)
    assertFalse(state.isPauseEnabled)
    assertFalse(state.isResumeEnabled)
    assertFalse(state.isResetEnabled)
  }
}


package com.rushi.modulesmanager.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationThrottleTest {

    private var now = 0L
    private val throttle = NotificationThrottle(clock = { now })

    /** The service signature leaves out the byte counters, so progress ticks repeat it. */
    private fun signature() = listOf<Any?>("download", "Wren.apk")

    @Test
    fun firstSignatureAlwaysPublishes() {
        assertTrue(throttle.shouldPublish(signature()))
    }

    @Test
    fun progressInsideTheSameSecondIsDropped() {
        assertTrue(throttle.shouldPublish(signature()))
        now = 200L
        assertFalse(throttle.shouldPublish(signature()))
        now = 900L
        assertFalse(throttle.shouldPublish(signature()))
    }

    @Test
    fun progressResumesOnceTheSecondPasses() {
        assertTrue(throttle.shouldPublish(signature()))
        now = 1_000L
        assertTrue(throttle.shouldPublish(signature()))
        now = 1_400L
        assertFalse(throttle.shouldPublish(signature()))
    }

    @Test
    fun aTextChangePublishesWithoutWaiting() {
        assertTrue(throttle.shouldPublish(signature()))
        now = 100L
        assertTrue(throttle.shouldPublish(listOf<Any?>("download", "Wren.apk", "Paused")))
        now = 200L
        assertTrue(throttle.shouldPublish(listOf<Any?>("batch", "Updating Foo", 1, 3)))
    }
}

package com.rushi.modulesmanager.data

/**
 * Limits how often a byte counter ticking inside an unchanged state redraws the foreground
 * notification. Anything that changes what the notification says, such as a new transfer, a
 * phase change, a pause or the next module in a batch, has a different signature and publishes
 * immediately.
 */
internal class NotificationThrottle(
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val minIntervalMs: Long = 1000L,
) {
    private var signature: List<Any?>? = null
    private var publishedAt = 0L

    fun shouldPublish(signature: List<Any?>): Boolean {
        val now = clock()
        val changed = signature == null || signature != this.signature
        if (!changed && now - publishedAt < minIntervalMs) return false
        this.signature = signature
        publishedAt = now
        return true
    }
}

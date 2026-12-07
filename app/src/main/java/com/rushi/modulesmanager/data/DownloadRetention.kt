package com.rushi.modulesmanager.data

/**
 * How long manually saved APKs stay in Download/ModulesManager.
 *
 * A week option removes the copies this app exported once they are older than the chosen
 * span. Files the user puts in that folder are never touched, because only entries matching
 * the exported name pattern are considered. [FOREVER] keeps everything and is the default, so
 * a fresh install never deletes an archive the user meant to keep.
 */
object DownloadRetention {
    const val FOREVER = -1
    const val DEFAULT_WEEKS = FOREVER

    /** Offered spans in weeks, with [FOREVER] last. */
    val WEEK_OPTIONS: List<Int> = listOf(1, 2, 4, FOREVER)

    private const val WEEK_MILLIS = 7L * 24 * 60 * 60 * 1_000

    /** A stored value this build does not offer falls back to keeping everything. */
    fun normalize(weeks: Int): Int = if (weeks in WEEK_OPTIONS) weeks else DEFAULT_WEEKS

    /** Providers with no timestamp keep their files rather than guessing at their age. */
    internal fun isExpired(storedAtMillis: Long, weeks: Int, nowMillis: Long): Boolean {
        val retention = normalize(weeks)
        if (retention == FOREVER) return false
        return storedAtMillis > 0L && nowMillis >= storedAtMillis &&
            nowMillis - storedAtMillis >= retention * WEEK_MILLIS
    }

    fun label(weeks: Int): String = when (val normalized = normalize(weeks)) {
        FOREVER -> "Keep forever"
        1 -> "1 week"
        else -> "$normalized weeks"
    }
}

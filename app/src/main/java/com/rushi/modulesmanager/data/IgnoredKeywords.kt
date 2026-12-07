package com.rushi.modulesmanager.data

/**
 * Keywords that hide repository modules from the browse list.
 *
 * A keyword is a rule, not a snapshot of what it matched when it was added, so a module the
 * index gains later is hidden without touching the list. It follows the same matching as
 * search: it splits on whitespace and every term has to occur in the title, package name or
 * summary. Explicitly ignored packages and update checks are deliberately unaffected.
 */
object IgnoredKeywords {
    /** Bounds the per-rebuild matching work and keeps the list readable. */
    const val MAX_KEYWORDS = 50

    /** Long enough for a package fragment; short enough that pasted text is rejected. */
    const val MAX_LENGTH = 64

    enum class AddResult { ADDED, DUPLICATE, INVALID, LIMIT }

    private val WHITESPACE = Regex("[\\s\\u00A0\\u3000]+")

    /** Trimmed keyword with runs of whitespace collapsed, or null when it cannot be used. */
    fun clean(raw: String): String? {
        val collapsed = raw.trim().replace(WHITESPACE, " ")
        return collapsed.takeIf { it.isNotEmpty() && it.length <= MAX_LENGTH }
    }

    fun contains(current: List<String>, keyword: String): Boolean =
        current.any { it.equals(keyword, ignoreCase = true) }

    /** The new keyword list and what stopped it, if anything. */
    fun add(current: List<String>, raw: String): Pair<List<String>, AddResult> {
        val keyword = clean(raw) ?: return current to AddResult.INVALID
        if (contains(current, keyword)) return current to AddResult.DUPLICATE
        if (current.size >= MAX_KEYWORDS) return current to AddResult.LIMIT
        return current + keyword to AddResult.ADDED
    }

    /** Whether [keyword] matches any of the text a module row shows. */
    fun hides(keyword: String, vararg fields: String?): Boolean =
        ModuleSearch.matches(ModuleSearch.terms(keyword), *fields)
}

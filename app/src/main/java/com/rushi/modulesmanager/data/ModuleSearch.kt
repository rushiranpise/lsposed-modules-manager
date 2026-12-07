package com.rushi.modulesmanager.data

/**
 * Case-insensitive search over the text a list shows for a module.
 *
 * A query splits on any run of whitespace, including the non-breaking and ideographic spaces
 * that come with text copied from a CJK page, and every term has to occur in at least one of
 * the searched fields. `foo bar` therefore matches a module whose title holds one word and
 * whose package name holds the other, instead of looking for that exact string including the
 * space.
 */
object ModuleSearch {
    private val SEPARATOR = Regex("[\\s\\u00A0\\u3000]+")

    /** Terms of [query], or an empty list when the query is blank. */
    fun terms(query: String): List<String> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) emptyList() else trimmed.split(SEPARATOR)
    }

    /** Whether every term occurs in at least one of [fields]. Blank terms match nothing. */
    fun matches(terms: List<String>, vararg fields: String?): Boolean =
        terms.isNotEmpty() && terms.all { term ->
            fields.any { it?.contains(term, ignoreCase = true) == true }
        }
}

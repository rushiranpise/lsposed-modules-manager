package com.rushi.modulesmanager.data

/**
 * Reads a GitHub repository out of a link so a shared URL can be matched against the modules
 * in the index. Release, issue and commit links all carry the owner and repository in the same
 * two path segments, which is all the match needs.
 */
object RepoLinks {
    private val GITHUB = Regex("github\\.com/([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)")

    /** `owner/repository` in lower case, or null when the link is not a GitHub repository. */
    fun repositoryOf(url: String?): String? {
        val match = GITHUB.find(url?.trim().orEmpty()) ?: return null
        val owner = match.groupValues[1]
        val name = match.groupValues[2].removeSuffix(".git")
        if (owner.isEmpty() || name.isEmpty()) return null
        return "$owner/$name".lowercase()
    }

    /** The first repository one of the module's links points at. */
    fun repositoryOf(module: RepoModule): String? =
        listOfNotNull(module.url, module.sourceUrl, module.homepageUrl)
            .firstNotNullOfOrNull(::repositoryOf)
}

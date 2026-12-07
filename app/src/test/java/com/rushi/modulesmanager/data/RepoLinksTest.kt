package com.rushi.modulesmanager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RepoLinksTest {

    @Test
    fun aReleaseLinkCarriesTheRepository() {
        assertEquals(
            "rushiranpise/lsposed-modules-manager",
            RepoLinks.repositoryOf(
                "https://github.com/rushiranpise/lsposed-modules-manager/releases/tag/v2.3.1",
            ),
        )
    }

    @Test
    fun theRepositoryIsCaseInsensitiveAndIgnoresAGitSuffix() {
        assertEquals("owner/repo", RepoLinks.repositoryOf("https://github.com/Owner/Repo.git"))
        assertEquals("owner/repo", RepoLinks.repositoryOf("github.com/owner/repo/issues/12"))
    }

    @Test
    fun otherLinksDoNotMatch() {
        assertNull(RepoLinks.repositoryOf("https://example.com/owner/repo"))
        assertNull(RepoLinks.repositoryOf(null))
        assertNull(RepoLinks.repositoryOf("just some words"))
    }

    @Test
    fun leftoverQueryAndFragmentStayOutOfTheName() {
        assertEquals(
            "owner/repo",
            RepoLinks.repositoryOf("https://github.com/owner/repo/releases?page=2#latest"),
        )
    }
}

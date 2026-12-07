package com.rushi.modulesmanager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModuleSearchTest {

    private fun matches(query: String, vararg fields: String?): Boolean =
        ModuleSearch.matches(ModuleSearch.terms(query), *fields)

    @Test
    fun blankQueryHasNoTerms() {
        assertEquals(emptyList<String>(), ModuleSearch.terms("   "))
        assertFalse(matches("", "Wren"))
    }

    @Test
    fun termsSplitOnOrdinaryWhitespace() {
        assertEquals(listOf("抖音", "微信"), ModuleSearch.terms("  抖音  微信 "))
    }

    @Test
    fun termsSplitOnNonBreakingAndIdeographicSpaces() {
        assertEquals(listOf("alpha", "beta"), ModuleSearch.terms("alpha\u00A0beta"))
        assertEquals(listOf("alpha", "beta"), ModuleSearch.terms("alpha\u3000beta"))
    }

    @Test
    fun everyTermHasToAppearButNotInTheSameField() {
        assertTrue(matches("douyin wechat", "Douyin helper", "com.example.wechat"))
        assertFalse(matches("douyin wechat", "Douyin helper", "com.example.douyin"))
    }

    @Test
    fun matchingIgnoresCaseAndBlankFields() {
        assertTrue(matches("WREN", null, "Wren Enhancer", "wren.test"))
        assertTrue(matches("enhancer wren", null, "Wren Enhancer", "wren.test"))
        assertFalse(matches("wren", null, null))
    }
}

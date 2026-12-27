package com.wrick.dexor

import com.wrick.dexor.model.BatchProgress
import com.wrick.dexor.model.CompileMode
import com.wrick.dexor.shizuku.DexManager
import com.wrick.dexor.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DexorOptionsTest {
    @Test
    fun defaultCommandUsesTheProfileGuidedFilter() {
        assertEquals(
            "cmd package compile -m speed-profile -f com.example.app",
            DexManager.compileCommand("com.example.app", CompileMode.DEFAULT)
        )
    }

    @Test
    fun allFiltersRemainSelectable() {
        assertEquals(
            setOf("verify", "space", "speed-profile", "speed", "everything"),
            CompileMode.entries.map { it.id }.toSet()
        )
    }

    @Test
    fun batchEstimateCountsTheCurrentPackageAndUsesTheSelectedMode() {
        val batch = BatchProgress(1, 3, "com.example.app", CompileMode.DEFAULT)
        assertEquals(2 * CompileMode.SPEED_PROFILE.estimatedSecondsPerApp, batch.remainingSeconds)
        assertEquals(60, batch.copy(mode = CompileMode.SPEED).remainingSeconds)
    }

    @Test
    fun onlySystemThemeFollowsTheDevice() {
        for (systemDark in listOf(false, true)) {
            assertEquals(systemDark, ThemeMode.SYSTEM.isDark(systemDark))
            assertFalse(ThemeMode.LIGHT.isDark(systemDark))
            assertTrue(ThemeMode.DARK.isDark(systemDark))
        }
    }
}

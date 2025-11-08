package com.family.grandparentlauncher.util

import org.junit.Assert.*
import org.junit.Test

class MissedCallStoreTest {

    @Test
    fun testMissedCallStoreExists() {
        // Basic test to ensure the object exists and has the expected constant
        assertEquals("missed_calls", MissedCallStore.PREF_NAME)
    }

    @Test
    fun testSingletonBehavior() {
        // Test that we get the same instance
        val instance1 = MissedCallStore
        val instance2 = MissedCallStore
        assertSame(instance1, instance2)
    }

    @Test
    fun testPrefNameConstant() {
        // Test that the preference name is correctly defined
        assertNotNull(MissedCallStore.PREF_NAME)
        assertTrue(MissedCallStore.PREF_NAME.isNotEmpty())
    }
}

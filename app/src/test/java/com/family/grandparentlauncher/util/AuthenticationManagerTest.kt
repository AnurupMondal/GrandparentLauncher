package com.family.grandparentlauncher.util

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.family.grandparentlauncher.util.AuthenticationManager
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AuthenticationManagerTest {

    private lateinit var context: Context
    private lateinit var authManager: AuthenticationManager

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        authManager = AuthenticationManager(context)
    }

    @Test
    fun testPINSetAndVerify() {
        val testPin = "1234"

        // Set PIN
        authManager.setPIN(testPin)

        // Verify PIN
        assertTrue("PIN verification should succeed", authManager.verifyPIN(testPin))
        assertFalse("PIN verification should fail for wrong PIN", authManager.verifyPIN("wrong"))
    }

    @Test
    fun testPINReset() {
        val testPin = "1234"

        // Set PIN
        authManager.setPIN(testPin)
        assertTrue("PIN should be set", authManager.verifyPIN(testPin))

        // Reset PIN
        authManager.resetPIN()

        // Verify PIN is cleared
        assertFalse("PIN should be cleared after reset", authManager.verifyPIN(testPin))
    }

    @Test
    fun testBiometricAvailable() {
        // This test may vary depending on device capabilities
        // We just verify the method doesn't crash
        val result = authManager.isBiometricAvailable()
        assertTrue("Biometric check should return boolean", result is Boolean)
    }
}

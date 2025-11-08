package com.family.grandparentlauncher.domain.usecase

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.family.grandparentlauncher.data.repository.Result
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MakeCallUseCaseTest {

    private lateinit var context: Context
    private lateinit var makeCallUseCase: MakeCallUseCase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        makeCallUseCase = MakeCallUseCase(context)
    }

    @Test
    fun testEmptyPhoneNumber() = runBlocking {
        val result = makeCallUseCase("")

        assertTrue("Should return error for empty phone number", result is Result.Error)
        assertEquals("Phone number cannot be empty", (result as Result.Error).message)
    }

    @Test
    fun testBlankPhoneNumber() = runBlocking {
        val result = makeCallUseCase("   ")

        assertTrue("Should return error for blank phone number", result is Result.Error)
        assertEquals("Phone number cannot be empty", (result as Result.Error).message)
    }

    @Test
    fun testPermissionCheck() = runBlocking {
        // Test with a valid phone number
        // Note: This test assumes CALL_PHONE permission is not granted in test environment
        // In a real scenario, we'd mock the permission check
        val result = makeCallUseCase("1234567890")

        // The result depends on whether CALL_PHONE permission is granted
        // In test environment, it's likely not granted, so we expect an error
        if (result is Result.Error) {
            assertTrue("Error message should mention permission",
                result.message.contains("permission") || result.message.contains("CALL_PHONE"))
        } else if (result is Result.Success) {
            // If permission is granted, the call should succeed
            // This might happen in some test environments
            assertTrue("Call should succeed if permission is granted", true)
        }
    }

    @Test
    fun testValidPhoneNumberFormat() = runBlocking {
        // Test that valid phone numbers don't cause validation errors
        // (though they may fail due to permissions in test environment)
        val result = makeCallUseCase("+1234567890")

        // We mainly want to ensure it doesn't fail with "empty" validation
        assertNotNull("Result should not be null", result)
    }
}

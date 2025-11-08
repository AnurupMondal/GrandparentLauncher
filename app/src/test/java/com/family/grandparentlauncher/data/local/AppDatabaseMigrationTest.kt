package com.family.grandparentlauncher.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseMigrationTest {

    private val TEST_DB = "migration-test"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        listOf(),
        FrameworkSQLiteOpenHelperFactory()
    )

    /**
     * Test that database creates correctly at current version
     */
    @Test
    fun testDatabaseCreation() {
        val db = helper.createDatabase(TEST_DB, 1)

        // Verify we can create a database without errors
        assertTrue("Database should be created successfully", db.isOpen)

        db.close()
    }

    /**
     * Test migration infrastructure is ready for future migrations.
     * This serves as a template for when actual migrations are implemented.
     */
    @Test
    fun testMigrationInfrastructure() {
        // Test that we can create a database at version 1
        val db = helper.createDatabase(TEST_DB, 1)
        assertTrue("Database should be created successfully", db.isOpen)

        // Basic validation that the database is functional
        val cursor = db.query("SELECT 1")
        assertTrue("Should be able to execute queries", cursor.moveToFirst())
        cursor.close()

        db.close()
    }
}

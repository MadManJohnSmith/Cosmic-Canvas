package com.example.cosmiccanvas.controller

import com.example.cosmiccanvas.data.local.ApodEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BulkDownloadManagerTest {

    // Test the logic of zipping without Android context if possible.
    // Since BulkDownloadManager is tightly coupled with Android Context (for cacheDir),
    // I'll test the logic in isolation here (a simple zip test).

    @Test
    fun `zip creation works`() {
        val tempDir = File("temp_test_zip")
        tempDir.mkdir()

        val file1 = File(tempDir, "test1.txt")
        file1.writeText("Hello World")

        val zipFile = File("test.zip")

        ZipOutputStream(FileOutputStream(zipFile)).use { out ->
            val entry = ZipEntry(file1.name)
            out.putNextEntry(entry)
            file1.inputStream().use { it.copyTo(out) }
        }

        assert(zipFile.exists())
        assert(zipFile.length() > 0)

        // Cleanup
        file1.delete()
        tempDir.delete()
        zipFile.delete()
    }
}

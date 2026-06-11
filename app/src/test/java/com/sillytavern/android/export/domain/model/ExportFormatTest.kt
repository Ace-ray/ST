package com.sillytavern.android.export.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ExportFormatTest {

    @Test
    fun `ExportFormat should have JSON format`() {
        assertEquals("JSON", ExportFormat.JSON.name)
    }

    @Test
    fun `ExportFormat should have MARKDOWN format`() {
        assertEquals("MARKDOWN", ExportFormat.MARKDOWN.name)
    }

    @Test
    fun `ExportFormat should have TXT format`() {
        assertEquals("TXT", ExportFormat.TXT.name)
    }

    @Test
    fun `ExportFormat should have CSV format`() {
        assertEquals("CSV", ExportFormat.CSV.name)
    }

    @Test
    fun `ExportFormat should have exactly 4 formats`() {
        assertEquals(4, ExportFormat.values().size)
    }
}
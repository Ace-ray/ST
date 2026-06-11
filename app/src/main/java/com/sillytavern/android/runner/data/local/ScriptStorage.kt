package com.sillytavern.android.runner.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ScriptStorage(private val context: Context) {
    private val scriptsDir: File
        get() = File(context.filesDir, "scripts").also { it.mkdirs() }

    suspend fun saveScript(name: String, content: String) = withContext(Dispatchers.IO) {
        File(scriptsDir, name).writeText(content)
    }

    suspend fun loadScript(name: String): String? = withContext(Dispatchers.IO) {
        val file = File(scriptsDir, name)
        if (file.exists()) file.readText() else null
    }

    suspend fun deleteScript(name: String) = withContext(Dispatchers.IO) {
        File(scriptsDir, name).delete()
    }

    suspend fun listScripts(): List<String> = withContext(Dispatchers.IO) {
        scriptsDir.listFiles()?.map { it.name } ?: emptyList()
    }
}

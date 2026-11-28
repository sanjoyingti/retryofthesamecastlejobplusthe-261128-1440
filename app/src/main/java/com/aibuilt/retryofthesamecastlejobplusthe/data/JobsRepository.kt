package com.aibuilt.retryofthesamecastlejobplusthe.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class JobRecord(
    val id: String = "",
    val company: String = "",
    val title: String = "",
    val location: String = "",
    val link: String = "",
    val status: String = "Interested",
    val date: String = "",
    val notes: String = "",
    val retryFocus: String = "",
    val attempt: Int = 1
)

/**
 * Stores the job list in a small JSON file inside the app's private storage.
 * Every read and write happens off the main thread.
 */
class JobsRepository(context: Context) {
    private val appContext: Context = context.applicationContext
    private val dataFile: File = File(appContext.filesDir, "jobs.json")
    private val tempFile: File = File(appContext.filesDir, "jobs.json.tmp")

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val listSerializer = ListSerializer(JobRecord.serializer())

    suspend fun load(): Result<List<JobRecord>> = withContext(Dispatchers.IO) {
        runCatching {
            if (!dataFile.exists()) {
                emptyList()
            } else {
                val text = dataFile.readText()
                if (text.isBlank()) emptyList() else json.decodeFromString(listSerializer, text)
            }
        }
    }

    suspend fun save(jobs: List<JobRecord>): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = json.encodeToString(listSerializer, jobs)
            tempFile.writeText(payload)
            if (dataFile.exists()) {
                dataFile.delete()
            }
            if (!tempFile.renameTo(dataFile)) {
                dataFile.writeText(payload)
                tempFile.delete()
            }
        }
    }
}

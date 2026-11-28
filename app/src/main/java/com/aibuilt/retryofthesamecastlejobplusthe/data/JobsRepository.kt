package com.aibuilt.retryofthesamecastlejobplusthe.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class JobRecord(
    val id: String,
    val company: String,
    val title: String,
    val location: String,
    val link: String,
    val status: String,
    val date: String,
    val notes: String,
    val retryFocus: String,
    val attempt: Int
)

class JobsRepository(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "castle_job_records",
        Context.MODE_PRIVATE
    )

    fun load(): List<JobRecord> {
        val raw = preferences.getString(KEY_RECORDS, "[]") ?: "[]"
        val array = JSONArray(raw)
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val id = item.optString("id")
                if (id.isBlank()) continue
                add(
                    JobRecord(
                        id = id,
                        company = item.optString("company"),
                        title = item.optString("title"),
                        location = item.optString("location"),
                        link = item.optString("link"),
                        status = item.optString("status", "Interested"),
                        date = item.optString("date"),
                        notes = item.optString("notes"),
                        retryFocus = item.optString("retryFocus"),
                        attempt = item.optInt("attempt", 1).coerceAtLeast(1)
                    )
                )
            }
        }
    }

    fun save(records: List<JobRecord>) {
        val array = JSONArray()
        records.forEach { record ->
            array.put(
                JSONObject()
                    .put("id", record.id)
                    .put("company", record.company)
                    .put("title", record.title)
                    .put("location", record.location)
                    .put("link", record.link)
                    .put("status", record.status)
                    .put("date", record.date)
                    .put("notes", record.notes)
                    .put("retryFocus", record.retryFocus)
                    .put("attempt", record.attempt)
            )
        }
        check(preferences.edit().putString(KEY_RECORDS, array.toString()).commit()) {
            "Could not save your job records."
        }
    }

    companion object {
        private const val KEY_RECORDS = "records"
    }
}

package com.example.appreader.data.history

import android.content.Context
import com.example.appreader.domain.model.Leitura
import org.json.JSONArray
import org.json.JSONObject

/**
 * Implementação simples usando SharedPreferences com serialização mínima em JSON.
 */
class SharedPrefHistoryRepository(private val context: Context): HistoryRepository {
    private val prefs = context.getSharedPreferences("history_prefs", Context.MODE_PRIVATE)
    private val KEY = "history_json"

    override fun save(leitura: Leitura) {
        val current = prefs.getString(KEY, null)
        val arr = if (current.isNullOrBlank()) JSONArray() else JSONArray(current)
        // salva no início
        val obj = JSONObject().apply {
            put("texto", leitura.texto)
            put("ts", leitura.timestamp)
        }
        // new array with obj first
        val newArr = JSONArray().apply {
            put(obj)
            for (i in 0 until arr.length()) put(arr.get(i))
        }
        prefs.edit().putString(KEY, newArr.toString()).apply()
    }

    override fun getAll(): List<Leitura> {
        val current = prefs.getString(KEY, null) ?: return emptyList()
        val arr = JSONArray(current)
        val list = mutableListOf<Leitura>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val texto = o.optString("texto", "")
            val ts = o.optLong("ts", System.currentTimeMillis())
            list.add(Leitura(texto, ts))
        }
        return list
    }

    override fun clear() {
        prefs.edit().remove(KEY).apply()
    }
}

package com.example.flightsearch.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Khởi tạo DataStore mở rộng cho Context
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "flight_search_preferences")

class UserPreferencesRepository(private val context: Context) {

    private companion object {
        val SEARCH_QUERY = stringPreferencesKey("search_query")
    }

    // Luồng dữ liệu (Flow) đọc từ khóa tìm kiếm liên tục từ DataStore
    val searchModifierFlow: Flow<String> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[SEARCH_QUERY] ?: "" // Nếu trống thì trả về chuỗi rỗng
        }

    // Hàm dùng để ghi (lưu) từ khóa tìm kiếm mới vào DataStore
    suspend fun saveSearchQuery(searchQuery: String) {
        context.dataStore.edit { preferences ->
            preferences[SEARCH_QUERY] = searchQuery
        }
    }
}
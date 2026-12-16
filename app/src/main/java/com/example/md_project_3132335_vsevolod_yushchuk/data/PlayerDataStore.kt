package com.example.md_project_3132335_vsevolod_yushchuk.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


private val Context.dataStore by preferencesDataStore(
    name = "player_data"
)


class PlayerDataStore(
    private val context: Context
) {

    companion object {

        private val COINS = intPreferencesKey("coins")

        private val COMPLETED_CHAPTERS =
            stringSetPreferencesKey("completed_chapters")
    }


    val coins: Flow<Int> =
        context.dataStore.data.map { preferences ->
            preferences[COINS] ?: 0
        }


    val completedChapters: Flow<Set<String>> =
        context.dataStore.data.map { preferences ->
            preferences[COMPLETED_CHAPTERS] ?: emptySet()
        }


    suspend fun addCoins(amount: Int) {

        context.dataStore.edit { preferences ->

            val current =
                preferences[COINS] ?: 0

            preferences[COINS] =
                current + amount
        }
    }


    suspend fun completeChapter(
        chapterName: String
    ) {

        context.dataStore.edit { preferences ->

            val chapters =
                preferences[COMPLETED_CHAPTERS]
                    ?.toMutableSet()
                    ?: mutableSetOf()


            chapters.add(chapterName)


            preferences[COMPLETED_CHAPTERS] =
                chapters
        }
    }


    suspend fun resetProgress() {

        context.dataStore.edit { preferences ->

            preferences.clear()

        }
    }
}

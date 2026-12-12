package com.hamzaozcan.aol.data

import android.content.Context

/**
 * Kullanıcı tercihlerini ve istatistikleri SharedPreferences'ta tutar.
 */
class Store(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("aol_store", Context.MODE_PRIVATE)

    private val selectedIds = prefs.getStringSet("selected", emptySet())!!.toMutableSet()
    private val favoriteIds = prefs.getStringSet("favorites", emptySet())!!.toMutableSet()
    private val wrongIds = prefs.getStringSet("wrong", emptySet())!!.toMutableSet()

    var answered = prefs.getInt("answered", 0)
        private set
    var correct = prefs.getInt("correct", 0)
        private set

    val selected: Set<String> get() = selectedIds
    val favorites: Set<String> get() = favoriteIds
    val wrong: Set<String> get() = wrongIds

    fun isSelected(courseId: String): Boolean = courseId in selectedIds

    fun toggleSelected(courseId: String) {
        if (!selectedIds.add(courseId)) selectedIds.remove(courseId)
        persistSelection()
    }

    fun setSelected(ids: Set<String>) {
        selectedIds.clear()
        selectedIds.addAll(ids)
        persistSelection()
    }

    private fun persistSelection() {
        prefs.edit().putStringSet("selected", HashSet(selectedIds)).apply()
    }

    fun isFavorite(questionId: String): Boolean = questionId in favoriteIds

    fun toggleFavorite(questionId: String): Boolean {
        val added = if (favoriteIds.add(questionId)) {
            true
        } else {
            favoriteIds.remove(questionId)
            false
        }
        prefs.edit().putStringSet("favorites", HashSet(favoriteIds)).apply()
        return added
    }

    fun recordAnswer(questionId: String, isCorrect: Boolean) {
        answered += 1
        if (isCorrect) {
            correct += 1
            wrongIds.remove(questionId)
        } else {
            wrongIds.add(questionId)
        }
        prefs.edit()
            .putInt("answered", answered)
            .putInt("correct", correct)
            .putStringSet("wrong", HashSet(wrongIds))
            .apply()
    }

    fun clearWrong() {
        wrongIds.clear()
        prefs.edit().putStringSet("wrong", HashSet(wrongIds)).apply()
    }

    fun clearFavorites() {
        favoriteIds.clear()
        prefs.edit().putStringSet("favorites", HashSet(favoriteIds)).apply()
    }

    fun accuracy(): Int = if (answered == 0) 0 else (correct * 100.0 / answered).toInt()
}

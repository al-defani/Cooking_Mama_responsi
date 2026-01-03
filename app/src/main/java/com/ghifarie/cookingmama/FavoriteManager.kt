package com.ghifarie.cookingmama

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object FavoriteManager {

    private const val PREF_NAME = "favorite_pref"
    private const val KEY_FAVORITES = "favorite_recipes"

    fun getFavorites(context: Context): MutableList<Recipe> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_FAVORITES, null) ?: return mutableListOf()

        val type = object : TypeToken<MutableList<Recipe>>() {}.type
        return Gson().fromJson(json, type)
    }

    fun isFavorite(context: Context, recipeId: String): Boolean {
        return getFavorites(context).any { it.id == recipeId }
    }

    fun toggleFavorite(context: Context, recipe: Recipe): Boolean {
        val list = getFavorites(context)
        val isFav = list.any { it.id == recipe.id }

        if (isFav) {
            list.removeAll { it.id == recipe.id }
        } else {
            list.add(recipe)
        }
        save(context, list)
        return !isFav
    }

    private fun save(context: Context, list: List<Recipe>) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_FAVORITES, Gson().toJson(list))
            .apply()
    }
}

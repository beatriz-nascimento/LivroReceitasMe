package com.dhiego.livroreceitas.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class RecipeRepository(context: Context) {
    private val prefs = context.getSharedPreferences("recipes", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getAll(): List<Recipe> {
        val json = prefs.getString("list", "[]") ?: "[]"
        val type = object : TypeToken<List<Recipe>>() {}.type
        return gson.fromJson(json, type)
    }

    fun save(recipe: Recipe) {
        val list = getAll().toMutableList()
        val index = list.indexOfFirst { it.id == recipe.id }
        if (index >= 0) list[index] = recipe else list.add(recipe)
        prefs.edit().putString("list", gson.toJson(list)).apply()
    }

    fun delete(id: String) {
        val list = getAll().filter { it.id != id }
        prefs.edit().putString("list", gson.toJson(list)).apply()
    }

    fun getById(id: String): Recipe? = getAll().find { it.id == id }
}
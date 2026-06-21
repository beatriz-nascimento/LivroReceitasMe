package com.dhiego.livroreceitas.data

import java.util.UUID

data class Recipe(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: String = "",
    val ingredients: String,
    val instructions: String,
    val notes: String = ""
)
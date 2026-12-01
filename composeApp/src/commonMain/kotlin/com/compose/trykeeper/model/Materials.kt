package com.compose.trykeeper.model

data class Materials(
    val idMaterial: Int = 0,
    val name: String = "",
    val type: String = "",
    val color: String = "",
    val price: Double = 0.0,
    val stock: Int = 0
)
